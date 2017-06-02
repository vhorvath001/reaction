package org.reaction.engine.controller;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Map;
import java.util.UUID;

import javax.transaction.Transactional;

import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.domain.ScheduledExecutionFlow;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ExecutionFlowService;
import org.reaction.engine.persistence.service.ScheduledExecutionFlowService;
import org.reaction.engine.scheduling.Scheduler;
import org.reaction.engine.service.ExecutionFlowMachineService;
import org.reaction.engine.utils.ErrorHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.support.CronSequenceGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/executionflow", produces = MediaType.APPLICATION_JSON_VALUE)
public class ExecutionFlowManagerController extends ParentController {
	
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ExecutionFlowManagerController.class);

	@Autowired
	private ExecutionFlowMachineService executionFlowMachineService;
	@Autowired
	private Scheduler scheduler;
	@Autowired
	private EventService eventService;
	@Autowired
	private EventLifeService eventLifeService;
	@Autowired
	private ScheduledExecutionFlowService scheduledExecutionFlowService;
	@Autowired
	private ExecutionFlowService executionFlowService;
	@Autowired
	private ErrorHandler errorHandler;
	
	
	@RequestMapping(value = "/start/manual", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Transactional
	// the request can arrive from the Executor: start it right now or schedule it once
	public @ResponseBody String startExecutionFlowManually(@RequestBody Map<String,String> request) throws ReactionExecutionFlowException {
		LOGGER.info("A request arrived to start the following executionFlow manually. request={}", request);
		
		String uuid = UUID.randomUUID().toString();
		// getting the execution flow id from the request
		Long executionFlowId = null;
		try {
			executionFlowId = Long.valueOf(request.get("executionFlowId").toString());
		} catch(Exception e) {
			throw new ReactionRuntimeException("The request doesn't contain the scheduled execution flowId id!");
		}
		ExecutionFlow executionFlow = executionFlowService.getExecutionFlow(executionFlowId);
		// getting the reason (why to execute the flow ) from the request
		String reason = request.get("reason").toString();
		
		// starting the execution flow now
		if (request.get("date") == null) {
			// creating an Event
			Event event = Event.builder()
							   .identifier(uuid)
							   .initiatedBy(EventInitiatorEnum.MANUALLY)
							   .executionFlow(executionFlow)
							   .startDate(Calendar.getInstance())
							   .reason(reason).build();
			LOGGER.debug("I built the following Event: \n{}", event);
			
			try {
				// start the executionFlow
				event = executionFlowMachineService.startIt(event);
			} catch(Throwable t) {
				LOGGER.error("Error happened when started the execution flow!", t);
				errorHandler.handleError(event, t);
			}
		}
		// scheduling the execution flow
		else {
			// getting the start date (when to schedule the exec flow to) from the request (if it is empty then it has to be executed now)
			Calendar startDate = Calendar.getInstance();
			try {
				startDate.setTime(new SimpleDateFormat("yyyy.MM.dd HH:mm:dd").parse(request.get("date")));
			} catch(Exception e) {
				throw new ReactionRuntimeException("The request doesn't contain the start date or it is invalid!");
			}
			// creating an Event and store it
			Event event = Event.builder()
							   .identifier(uuid)
							   .initiatedBy(EventInitiatorEnum.MANUALLY)
							   .status(EventStatusEnum.SCHEDULED)
							   .startDate(startDate)
							   .started(false)
							   .executionFlow(executionFlow)
							   .reason(reason).build();
			Event savedEvent = eventService.save(event);
			LOGGER.debug("The following Event is saved: \n{}", savedEvent);

			// scheduling it
			scheduler.schedule(savedEvent);
		}
		return uuid;
	}
	
	
	@RequestMapping(value = "/start/scheduled", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
	@Transactional
	// the request can arrive from the Scheduler: regular scheduling
	public void scheduleExecutionFlow(@RequestBody Map<String,String> request) {
		LOGGER.info("A request arrived to schedule an executionFlow. request={}", request);
		
		// getting the scheduled execution flow id from the request
		Long scheduledExecutionFlowId = null;
		try {
			scheduledExecutionFlowId = Long.valueOf(request.get("scheduledExecutionFlowId").toString());
		} catch(Exception e) {
			throw new ReactionRuntimeException("The request doesn't contain the scheduled execution flowId id!");
		}
		// getting the DO
		ScheduledExecutionFlow scheduledExecutionFlow = scheduledExecutionFlowService.getScheduledExecutionFlow(scheduledExecutionFlowId);
		
		// calculating the future date when the execution flow will run
		CronSequenceGenerator cronSequenceGenerator = new CronSequenceGenerator(scheduledExecutionFlow.getCronExpression());
		Calendar next = Calendar.getInstance();
		next.setTime(cronSequenceGenerator.next(Calendar.getInstance().getTime()));

		// set the setScheduledAlready property to true
		scheduledExecutionFlow.setScheduledAlready(true);
		scheduledExecutionFlow.setErrorAtLastRun(null);
		scheduledExecutionFlowService.save(scheduledExecutionFlow);
		
		// creating an Event and store it
		Event event = Event.builder()
						   .identifier(UUID.randomUUID().toString())
						   .initiatedBy(EventInitiatorEnum.BY_SCHEDULER)
						   .status(EventStatusEnum.SCHEDULED)
						   .startDate(next)
						   .started(false)
						   .executionFlow(scheduledExecutionFlow.getExecutionFlow())
						   .scheduledExecutionFlow(scheduledExecutionFlow).build();
		Event savedEvent = eventService.save(event);
		LOGGER.debug("The following Event is saved: \n{}", savedEvent);

		// scheduling it to run in the maintenance window
		scheduler.schedule(savedEvent);
	}
	

	@RequestMapping(value = "/stop/scheduled", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
	@Transactional
	// the request can arrive from the Scheduler
	public void stopSchedulingExecutionFlow(@RequestBody Map<String,String> request) {
		LOGGER.info("A request arrived to stop the scheduling of an executionFlow. request={}", request);
		
		// getting the scheduled execution flow id from the request
		Long scheduledExecutionFlowId = null;
		try {
			scheduledExecutionFlowId = Long.valueOf(request.get("scheduledExecutionFlowId").toString());
		} catch(Exception e) {
			throw new ReactionRuntimeException("The request doesn't contain the scheduled execution flowId id!");
		}
		// getting the DO
		ScheduledExecutionFlow scheduledExecutionFlow = scheduledExecutionFlowService.getScheduledExecutionFlow(scheduledExecutionFlowId);
		
		// set the setScheduledAlready property to true
		scheduledExecutionFlow.setScheduledAlready(false);
		scheduledExecutionFlowService.save(scheduledExecutionFlow);
	}

	
	@RequestMapping(value = "/start/eventlife", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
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


	@RequestMapping(value = "/approve", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
	@Transactional
	public void approve(@RequestBody Map<String,String> request) throws ReactionExecutionFlowException {
		LOGGER.info("The following event is approved: {}", request);
		// getting the event 
		Long eventId = null;
		try {
			eventId = Long.valueOf(request.get("eventId").toString());
		} catch(Exception e) {
			throw new ReactionRuntimeException("The request doesn't contain the event id!");
		}
		Event event = eventService.getEvent(eventId);
		// set to CONFIRMED
		event.setStatus(EventStatusEnum.CONFIRMED);
		eventService.save(event);
		// save an event life record with CONFIRMED
		EventLife eventLife = EventLife.builder()
				   .date(Calendar.getInstance())
				   .event(event)
				   .eventStatus(EventStatusEnum.CONFIRMED)
				   .order(-2).build();
		eventLifeService.save(eventLife);
		// call the exec flow machine
		executionFlowMachineService.startIt(event);
	}	

}