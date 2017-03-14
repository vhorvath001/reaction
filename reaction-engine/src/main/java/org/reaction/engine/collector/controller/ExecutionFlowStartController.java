package org.reaction.engine.collector.controller;

import java.util.Calendar;
import java.util.Map;
import java.util.UUID;

import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.domain.ScheduledExecutionFlow;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledEventService;
import org.reaction.engine.persistence.service.ScheduledExecutionFlowService;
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

@Controller
@RequestMapping("/executionflow/start")
public class ExecutionFlowStartController extends ParentController {
	
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ExecutionFlowStartController.class);

	@Autowired
	private ExecutionFlowMachineService executionFlowMachineService;
	@Autowired
	private ScheduledEventService scheduledEventService;
	@Autowired
	private Scheduler scheduler;
	@Autowired
	private EventService eventService;
	@Autowired
	private EventLifeService eventLifeService;
	@Autowired
	private ScheduledExecutionFlowService scheduledExecutionFlowService;
	
	
	@RequestMapping(value = "/manual", method = RequestMethod.POST, consumes = "application/json")
	public void startExecutionFlowManually(@RequestBody ExecutionFlow executionFlow, 
													  @RequestBody String reason) throws ReactionExecutionFlowException {
		LOGGER.info("A request arrived to start the following executionFlow manually. \n{}\nReason = {}", executionFlow, reason);
		
		// creating an Event
		Event event = Event.builder()
						   .identifier(UUID.randomUUID().toString())
						   .initiatedBy(EventInitiatorEnum.MANUALLY)
						   .executionFlow(executionFlow)
						   .reason(reason).build();
		LOGGER.debug("I built the following Event: \n{}", event);
		
		// start the executionFlow
		executionFlowMachineService.startIt(event);
	}
	
	
	@RequestMapping(value = "/scheduled", method = RequestMethod.POST, consumes = "application/json")
	public void scheduleExecutionFlow(@RequestBody ExecutionFlow executionFlow, 
			  									 @RequestBody String reason,
			  									 // org.springframework.scheduling.support.CronSequenceGenerator
			  									 @RequestBody String cronExpression) {
		LOGGER.info("A request arrived to scedule following executionFlow. \n{}\nReason = {}\nCron expression = ", executionFlow, reason, cronExpression);
		
		// creating a ScheduledExecutionFlow and store it
		ScheduledExecutionFlow scheduledExecutionFlow = ScheduledExecutionFlow.builder()
													                          .cronExpression(cronExpression)
													                          .reason(reason)
													                          .executionFlow(executionFlow).build();
		ScheduledExecutionFlow storedScheduledExecutionFlow = scheduledExecutionFlowService.save(scheduledExecutionFlow);
		LOGGER.debug("The following ScheduledExecutionFlow is saved: \n{}", storedScheduledExecutionFlow);
		
		// creating an Event and store it
		Event event = Event.builder()
						   .identifier(UUID.randomUUID().toString())
						   .initiatedBy(EventInitiatorEnum.BY_SCHEDULER)
						   .executionFlow(executionFlow)
						   .scheduledExecutionFlow(storedScheduledExecutionFlow).build();
		Event savedEvent = eventService.save(event);
		LOGGER.debug("The following Event is saved: \n{}", savedEvent);

		// storing the executionFlow into the DB
		CronSequenceGenerator cronSequenceGenerator = new CronSequenceGenerator(cronExpression);
		Calendar next = Calendar.getInstance();
		next.setTime(cronSequenceGenerator.next(Calendar.getInstance().getTime()));
		ScheduledEvent scheduledEvent = ScheduledEvent.builder().scheduledStartDate(next)
															 .isStarted(false)
															 .event(savedEvent).build();
		ScheduledEvent storedScheduledEvent = scheduledEventService.save(scheduledEvent);
		LOGGER.debug("The following ScheduledEvent is saved: \n{}", storedScheduledEvent);
		
		// scheduling it to run in the maintenance window
		scheduler.schedule(storedScheduledEvent);
	}
	

	@RequestMapping(value = "/eventlife", method = RequestMethod.POST, consumes = "application/json")
	public void restartEventLife(@RequestBody Map<String,String> request) throws ReactionExecutionFlowException {
		LOGGER.info("A request arrived to restart a failed event life. eventLifeId={}", request);
		
		// getting the event life id from the request
		Long eventLifeId = null;
		try {
			eventLifeId = Long.valueOf(request.get("eventLifeId").toString());
		} catch(Exception e) {
			throw new ReactionRuntimeException("The request doesn't contain the event life id!");
		}
		
		// getting the event life DO and ...
		EventLife eventLife = eventLifeService.getEventLife(eventLifeId);
		// restart the it
		executionFlowMachineService.restartEventLife(eventLife);
	}	
}
