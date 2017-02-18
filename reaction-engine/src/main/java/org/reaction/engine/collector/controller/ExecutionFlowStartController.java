package org.reaction.engine.collector.controller;

import java.util.Calendar;
import java.util.UUID;

import org.reaction.common.contants.EventTypeEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.domain.ScheduledTask;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledEventService;
import org.reaction.engine.persistence.service.ScheduledTaskService;
import org.reaction.engine.scheduling.Scheduler;
import org.reaction.engine.service.ExecutionFlowMachineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.support.CronSequenceGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/executionFlowStart")
public class ExecutionFlowStartController extends ParentController {
	
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ExecutionFlowStartController.class);

	@Autowired
	private ExecutionFlowMachineService executionFlowMachineService;
	@Autowired
	private ScheduledTaskService scheduledTaskService;
	@Autowired
	private Scheduler scheduler;
	@Autowired
	private EventService eventService;
	@Autowired
	private ScheduledEventService scheduledEventService;
	
	
	@RequestMapping(value = "/manual", method = RequestMethod.POST, consumes = "application/json")
	public @ResponseBody String startExecutionFlowManually(@RequestBody ExecutionFlow executionFlow, 
													  @RequestBody String reason) throws ReactionExecutionFlowException {
		LOGGER.info("A request arrived to start the following executionFlow manually. \n{}\nReason = {}", executionFlow, reason);
		
		// creating an Event
		Event event = Event.builder()
						   .identifier(UUID.randomUUID().toString())
						   .eventType(EventTypeEnum.START_MANUALLY)
						   .executionFlow(executionFlow)
						   .reason(reason).build();
		LOGGER.debug("I built the following Event: \n{}", event);
		
		// start the executionFlow
		executionFlowMachineService.startIt(event);
		
		return OK;
	}
	
	
	@RequestMapping(value = "/scheduled", method = RequestMethod.POST, consumes = "application/json")
	public @ResponseBody String scheduleExecutionFlow(@RequestBody ExecutionFlow executionFlow, 
			  									 @RequestBody String reason,
			  									 // org.springframework.scheduling.support.CronSequenceGenerator
			  									 @RequestBody String cronExpression) {
		LOGGER.info("A request arrived to scedule following executionFlow. \n{}\nReason = {}\nCron expression = ", executionFlow, reason, cronExpression);
		
		// creating a ScheduledEvent and store it
		ScheduledEvent scheduledEvent = ScheduledEvent.builder()
													  .cronExpression(cronExpression)
													  .reason(reason)
													  .executionFlow(executionFlow).build();
		ScheduledEvent storedScheduledEvent = scheduledEventService.save(scheduledEvent);
		LOGGER.debug("The following ScheduledEvent is saved: \n{}", storedScheduledEvent);
		
		// creating an Event and store it
		Event event = Event.builder()
						   .identifier(UUID.randomUUID().toString())
						   .eventType(EventTypeEnum.SCHEDULED)
						   .executionFlow(executionFlow)
						   .scheduledEvent(storedScheduledEvent).build();
		Event savedEvent = eventService.save(event);
		LOGGER.debug("The following Event is saved: \n{}", savedEvent);

		// storing the executionFlow into the DB
		CronSequenceGenerator cronSequenceGenerator = new CronSequenceGenerator(cronExpression);
		Calendar next = Calendar.getInstance();
		next.setTime(cronSequenceGenerator.next(Calendar.getInstance().getTime()));
		ScheduledTask scheduledTask = ScheduledTask.builder().scheduledStartDate(next)
															 .isStarted(false)
															 .event(savedEvent).build();
		ScheduledTask storedScheduledTask = scheduledTaskService.save(scheduledTask);
		LOGGER.debug("The following ScheduledTask is saved: \n{}", storedScheduledTask);
		
		// scheduling it to run in the maintenance window
		scheduler.schedule(storedScheduledTask);
		
		return OK;
	}
	
}
