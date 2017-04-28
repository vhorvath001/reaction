package org.reaction.engine.tasks;

import java.util.Calendar;
import java.util.List;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.SuperCommand;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class SuperNextCommand extends SuperCommand {


	private static final Logger LOGGER = LoggerFactory.getLogger(SuperNextCommand.class);
	
	@Autowired
	private TaskService taskService;
	@Autowired
	private EventLifeService eventLifeService;
	@Autowired
	private EventService eventService;
	
	
	// if the taskId is not null it means that the next is called from if-else task and the next task is determined there
	// the taskId is null at any other case
	public void next(final Long taskId) throws ReactionExecutionFlowException {
		SuperCommand command = null;
		// searching for the next task to be executed
		if (taskId == null) {
			boolean stopCycles = false;
			SuperTask task = getSuperTask();
			while (!stopCycles) {
				// based on the parent task id (primaryTaskEntity or secondaryTaskEntity) and the order of the current task (-> getTaskId() ) the next task can be queried
				// if there isn't next task on this level then keep going up one level until finds the next task
				List<SuperCommand> commands = taskService.getNextTask(task.getPrimaryTaskId(), 
						                                              task.getSecondaryTaskId(), 
						                                              task.getExecutionFlow() == null ? null : task.getExecutionFlow().getId(), 
						                                              task.getOrder());
				if (commands.size() > 0) {
					stopCycles = true;
					command = commands.get(0);
				} else {
					// if we are at the top level but didn't find the next then we are at the end of the executionFlow
					if (task.getExecutionFlow() != null) {
						stopCycles = true;
					}
					// else going up one level
					else {
						task = taskService.getCommandById(task.getPrimaryTaskId() == null ? task.getSecondaryTaskId() : task.getPrimaryTaskId()).getSuperTask();
					}
				}
			}
		} else {
			command = taskService.getCommandById(taskId);
		}
		
		if (command != null) {
			// storing an EventLife record for the next task
			EventLife newEventLife = EventLife.builder()
					   					   .date(Calendar.getInstance())
					   					   .event(eventLife.getEvent())
					   					   .task(command)
					   					   .eventStatus(EventStatusEnum.STARTED)
					   					   .order(eventLife.getOrder() + 1).build();
			newEventLife.addToHistory();
			EventLife savedNewEventLife = eventLifeService.save( newEventLife );
			// executing the execute() method of the next task
			command.execute( savedNewEventLife );
		} else {
			// setting the endDate and successful properties of EventEntity
			Event event = eventLife.getEvent();
			event.setSuccessful(true);
			event.setEndDate(Calendar.getInstance());
			event.setStatus(EventStatusEnum.FINISHED);
			eventService.save(event);
			// no more task => end of executionFlow
			LOGGER.info("No more tasks in the execution flow, the flow finished successfully! event id = {}", event.getId());
		}
	}
	
	
}
