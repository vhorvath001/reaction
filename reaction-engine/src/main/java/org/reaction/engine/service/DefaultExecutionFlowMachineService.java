package org.reaction.engine.service;

import java.util.Calendar;

import javax.transaction.Transactional;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.contants.EventTypeEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ScheduledTask;
import org.reaction.common.domain.SuperCommand;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledTaskService;
import org.reaction.engine.persistence.service.TaskService;
import org.reaction.engine.scheduling.Scheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DefaultExecutionFlowMachineService implements ExecutionFlowMachineService {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(DefaultExecutionFlowMachineService.class);
	
	@Autowired
	private EventService eventService;
	@Autowired
	private EventLifeService eventLifeService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private ScheduledTaskService scheduledTaskService;
	@Autowired
	private Scheduler scheduler;

	
	// Before starting the execution flow the following checks have to be performed:
	//    1. if confirmation needed then ...
	//    2. if maintenance window is set and it is outside this window then it has to be scheduled
	@Override
	@Transactional
	public void startIt(Event event) throws ReactionExecutionFlowException {
		// if confirmation is needed to start the execution flow then it mustn't be started but
		if (!isConfirmationNeeded(event)) {
			// checking if maintenance window is set for the system and if we are in this window
			if (event.getErrorDetector().getSystem().getMaintenanceWindow().isInMaintenanceWindow() || event.getEventType().equals(EventTypeEnum.START_MANUALLY)) {
				LOGGER.info("A executionFlow will be started for \n{}.", event);
				// storing an EventEntity
				Calendar now = Calendar.getInstance();
				event.setSuccessful(false);
				event.setStartDate(now);
				Event savedEvent = eventService.save(event);
				LOGGER.debug("The Even is updated: \n{}", savedEvent);
				// querying the first task in the executionFlow
				ExecutionFlow executionFlow = ExecutionFlow.builder()
		                                    .id(event.getErrorDetector().getExecutionFlow().getId()).build();
				SuperCommand command = taskService.getTopByExecutionFlowEntityOrderByOrderAsc( executionFlow );
				LOGGER.debug("The following Command has been found with getTopByExecutionFlowEntityOrderByOrderAsc: \n{}", command);
				if (command != null) {
					// and storing an eventLifeEntity
					EventLife eventLife = EventLife.builder()
												   .date(now)
												   .event(savedEvent)
												   .task(command)
												   .eventStatus(EventStatusEnum.STARTED)
												   .order(0).build();
					EventLife savedEventLife = eventLifeService.save(eventLife);
					LOGGER.debug("The following EvenLife is saved: \n{}", savedEventLife);
					// starting the first task of the executionFlow
					eventLife.setId(savedEventLife.getId());
					command.execute( eventLife );
				} else {
					// TODO do I have to set the successful to true? Or set something else?
					LOGGER.warn("The executionFlow doesn't contain any task to be executed! id = {}", event.getErrorDetector().getExecutionFlow().getId());
				}
			}
			// the executionFlow cannot be started now but schedule it to run in the next maintenance window
			else {
				LOGGER.info("The event has to be scheduled \n{}.", event);
				// storing the event
				Event savedEvent = eventService.save(event);
				
				// storing the ScheduledTask to the DB
				Calendar next = event.getErrorDetector().getSystem().getMaintenanceWindow().nextInMaintenanceWindow();
				LOGGER.debug("The event is going to run on {}\n{}", next, savedEvent);
				ScheduledTask scheduledTask = ScheduledTask.builder().scheduledStartDate(next)
																	 .isStarted(false)
																	 .event(savedEvent).build();
				ScheduledTask storedScheduledTask = scheduledTaskService.save(scheduledTask);
				LOGGER.debug("The following ScheduledTask is saved: \n{}", storedScheduledTask);
				
				// scheduling it to run in the maintenance window
				scheduler.schedule(storedScheduledTask);
			}
		}
		// manual confirmation needed on the web application
		else {
			// save a eventLife
			
			// ???????? alter the event ???????
			????????????
		}
	}


	private boolean isConfirmationNeeded(Event event) {
		if (!event.getExecutionFlow().isConfirmationNeeded()) {
			return false;
		} else {
			// check if there is a confirmationNeeded eventLife record for the Event
			int cnt = eventLifeService.getCountByEventAndEventStatus(event, EventStatusEnum.CONFIRMATION_NEEDED);
			return cnt == 0;
		}
	}


}
