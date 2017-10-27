package org.reaction.engine.tasks;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.domain.ScheduledExecutionFlow;
import org.reaction.common.domain.SuperCommand;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.auth.AuthQuery;
import org.reaction.engine.mail.ReactionMailSender;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ExecutionFlowService;
import org.reaction.engine.persistence.service.ScheduledExecutionFlowService;
import org.reaction.engine.persistence.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.thymeleaf.context.Context;

public abstract class SuperNextCommand extends SuperCommand {


	private static final Logger LOGGER = LoggerFactory.getLogger(SuperNextCommand.class);
	
	@Autowired
	private TaskService taskService;
	@Autowired
	private EventLifeService eventLifeService;
	@Autowired
	private EventService eventService;
	@Autowired
	private ReactionMailSender reactionMailSender;
    @Autowired
    private ExecutionFlowService executionFlowService;
	@Autowired
	private ScheduledExecutionFlowService scheduledExecutionFlowService;
	@Autowired
	private AuthQuery authQuery;
	@Value("${reaction.management_web_app.endpoint}")
	private String managementWebAppEndpoint;
	
	
	// if the taskId is not null it means that the next is called from if-else task and the next task is determined there
	// the taskId is null at any other case
	public void next(final Long taskId) throws ReactionExecutionFlowException {
		SuperCommand command = null;
		// check if the event wasn't cancelled in the meantime
		Event event = eventService.getEvent(eventLife.getEvent().getId());
		if (event.getStatus().equals(EventStatusEnum.CANCELLED)) {
			LOGGER.info("The event was cancelled so the next task won't be executed! event identifier = {}", event.getIdentifier());
			return;
		}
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
					   					   .eventDate(Calendar.getInstance())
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
			event.setEndDate(Calendar.getInstance());
			event.setStatus(EventStatusEnum.FINISHED);
			eventService.save(event);
			// no more task => end of executionFlow
			LOGGER.info("No more tasks in the execution flow, the flow finished successfully! event id = {}", event.getId());
		}
	}
	
	
	@Override
	public void execute(EventLife eventLife) throws ReactionExecutionFlowException {
		try {
			super.execute(eventLife);
		} catch(Exception e) {
			try {
				LOGGER.error("Error happened during the execution of the command!", e);
				LOGGER.error("{}", eventLife);
				// setting the values for the template
		        final Context context = new Context(Locale.UK);
		        context.setVariable("event_identifier", eventLife.getEvent().getIdentifier());
		        context.setVariable("task_name", eventLife.getTask().getSuperTask().getName());
		        context.setVariable("task_type", eventLife.getTask().getSuperTask().getClass().getSimpleName());
		        context.setVariable("task_host", eventLife.getTask().getSuperTask() instanceof ExternalTask ? ((ExternalTask)eventLife.getTask().getSuperTask()).getHost() : "");
		        context.setVariable("task_command", eventLife.getTask().getSuperTask() instanceof ExternalTask ? ((ExternalTask)eventLife.getTask().getSuperTask()).getCommand() : "");
		        context.setVariable("eventLife_output", e.getMessage());
		        ExecutionFlow executionFlow = eventLife.getEvent().getErrorDetector() != null ? eventLife.getEvent().getErrorDetector().getExecutionFlow() : eventLife.getEvent().getExecutionFlow();
		        context.setVariable("executionFlow_name", executionFlowService.getExecutionFlow(executionFlow.getId()).getName());
		        context.setVariable("event_id", eventLife.getEvent().getId());
		        context.setVariable("web_gui_url", managementWebAppEndpoint);		        
		        // sending the mail
		        try {
			        // sending the mail
			        List<String> recipients = null;
			        if (executionFlow.getErrorMailSendingRecipients() != null && executionFlow.getErrorMailSendingRecipients().size() > 0) {
			        	// if the error mail sending is checked in the get recipients from there
			        	recipients = executionFlow.getErrorMailSendingRecipients();
			        } else {
			        	// otherwise the recipients are the members of the access groups assigned to the flow
			        	recipients = authQuery.getEmailsByAccesGroups(executionFlow.getAccessGroups());
			        }
        			reactionMailSender.sendMail(recipients, "Reaction Engine - Error occured when running an execution flow!", eventLife.getEvent(), context, "externalErrorMailTemplate");
				} catch(Exception e2) {
					LOGGER.error("The error mail cannot be sent out!", e2);
				}
				// altering the event
				Event event = eventLife.getEvent();
				event.setStatus(EventStatusEnum.FAILED);
				event.setEndDate(Calendar.getInstance());
				Event savedEvent = eventService.save(event);
				LOGGER.debug("The following Even is saved: \n{}", savedEvent);
				// altering the event life
				Calendar now = Calendar.getInstance();
//				StringWriter sw = new StringWriter();
//				e.printStackTrace(new PrintWriter(sw));
				eventLife.setEventDate(now);
				eventLife.setErrorMessage(e.getLocalizedMessage());
				eventLife.setEventStatus(EventStatusEnum.FAILED);
				eventLife.addToHistory();
				EventLife savedEventLife = eventLifeService.save( eventLife );
				LOGGER.debug("The following EvenLife is saved: \n{}", savedEventLife);
				// stop the related scheduler if there is any
				if (event.getScheduledExecutionFlow() != null) {
					ScheduledExecutionFlow scheduledExecutionFlow = event.getScheduledExecutionFlow();
					LOGGER.warn("Due to an error the scheduled execution flow (scheduled execution flow id={}) will be stopped!", scheduledExecutionFlow.getId());
					scheduledExecutionFlow.setScheduledAlready(false);
					scheduledExecutionFlow.setErrorAtLastRun(e.getMessage());
					scheduledExecutionFlowService.save(scheduledExecutionFlow);
				}
				
			} catch(Throwable t) {
				LOGGER.error("Great, an error occured while I tried to handle another one...!", t);
			}
			
		}
	}	
}
