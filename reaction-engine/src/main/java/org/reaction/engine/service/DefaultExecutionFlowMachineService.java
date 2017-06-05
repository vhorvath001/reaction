package org.reaction.engine.service;

import java.util.Calendar;

import javax.transaction.Transactional;

import org.reaction.common.contants.Constants;
import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.contants.ExecutionFlowStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.domain.SuperCommand;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ExecutionFlowService;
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
	private Scheduler scheduler;
	@Autowired
	private ExecutionFlowService executionFlowService;

	
	// Before starting the execution flow the following checks have to be performed:
	//    1. if confirmation needed then ...
	//    2. if maintenance window is set and it is outside this window then it has to be scheduled
	@Override
	public Event startIt(Event event) throws ReactionExecutionFlowException {
		Event savedEvent = null;
		Calendar now = Calendar.getInstance();
		// if confirmation is needed to start the execution flow then it mustn't be started
		//     ONLY if the initiator is the LOG (scheduled and manual execution will be started immediately even if the confirmation needed flag is true)
		//     if the event was just confirmed then it must go through
		if ( (event.getStatus() != null && event.getStatus().equals(EventStatusEnum.CONFIRMED)) ||
				(!isConfirmationNeeded(event) && !event.getInitiatedBy().equals(EventInitiatorEnum.BY_LOG)) ) {
			// checking if it is started manually or by the scheduler or maintenance window is set for the system and if we are in this window
			if (event.getInitiatedBy().equals(EventInitiatorEnum.MANUALLY) || event.getInitiatedBy().equals(EventInitiatorEnum.BY_SCHEDULER) || 
					event.getErrorDetector().getSystem().getMaintenanceWindow().isInMaintenanceWindow(event.getErrorDetector().getExecutionFlow().getExecutionTime())) {
				LOGGER.info("A executionFlow will be started for the following event\n{}.", event);
				// if the execution flow is not frozen yet (ie. making sure that it cannot be modified) then freeze it
				ExecutionFlow executionFlow = event.getErrorDetector() != null ? event.getErrorDetector().getExecutionFlow() : event.getExecutionFlow();
				if (!executionFlow.getStatus().equals(ExecutionFlowStatusEnum.FROZEN)) {
					executionFlow.setStatus(ExecutionFlowStatusEnum.FROZEN);
					executionFlowService.changeStatus(executionFlow, ExecutionFlowStatusEnum.FROZEN);
				}
				// storing an EventEntity
				event.setStartDate(now);
				event.setStatus(EventStatusEnum.STARTED);
				savedEvent = eventService.save(event);
				LOGGER.debug("The Even is updated: \n{}", savedEvent);
				// querying the first task in the executionFlow
				SuperCommand command = taskService.getTopByExecutionFlowEntityOrderByOrderAsc( executionFlow );
				LOGGER.debug("The following Command has been found with getTopByExecutionFlowEntityOrderByOrderAsc: \n{}", command);
				if (command != null) {
					doFinalCheck(savedEvent);
					// and storing an eventLifeEntity
					EventLife eventLife = EventLife.builder()
												   .date(now)
												   .event(savedEvent)
												   .task(command)
												   .eventStatus(EventStatusEnum.STARTED)
												   .order(0).build();
					eventLife.addToHistory();
					EventLife savedEventLife = eventLifeService.save(eventLife);
					LOGGER.debug("The following EvenLife is saved: \n{}", savedEventLife);
					// starting the first task of the executionFlow
					eventLife.setId(savedEventLife.getId());
					command.execute( eventLife );
				} else {
					// no task in the execution flow but it means that it was successful... (the start and end date will be the same)
					savedEvent.setStatus(EventStatusEnum.FINISHED);
					savedEvent.setEndDate(now);
					eventService.save(savedEvent);
					LOGGER.warn("The executionFlow doesn't contain any task to be executed! execution flow id = {}", ( savedEvent.getErrorDetector() != null ? 
							savedEvent.getErrorDetector().getExecutionFlow().getId() : savedEvent.getExecutionFlow().getId()));
				}
			}
			// the executionFlow cannot be started now but schedule it to run in the next maintenance window
			else {
				LOGGER.info("The event has to be scheduled as it is not in the maintenance window\n{}.", event);
				Calendar next = event.getErrorDetector().getSystem().getMaintenanceWindow().nextInMaintenanceWindow();
				// storing the event and eventLife
				event.setStatus(EventStatusEnum.SCHEDULED);
				event.setStarted(false);
				event.setStartDate(next);
				savedEvent = eventService.save(event);
				LOGGER.debug("The event below is going to run on {}\n{}", Constants.getDateFormat().format(next.getTime()), savedEvent);
				EventLife eventLife = EventLife.builder()
						                       .date(now)
						                       .event(savedEvent)
						                       .eventStatus(EventStatusEnum.SCHEDULED)
						                       .order(-1).build();
				eventLife.addToHistory();
				eventLifeService.save(eventLife);
				
				// scheduling it to run in the maintenance window
				scheduler.schedule(savedEvent);
			}
		}
		// manual confirmation needed on the web application
		else {
			// save a eventLife
			event.setStatus(EventStatusEnum.CONFIRMATION_NEEDED);
			event.setStartDate(Calendar.getInstance());
			savedEvent = eventService.save(event);
			EventLife eventLife = EventLife.builder()
										   .date(now)
										   .event(savedEvent)
										   .eventStatus(EventStatusEnum.CONFIRMATION_NEEDED)
										   .order(-2).build();
			eventLifeService.save(eventLife);
			// send mail - to the users who has can_use_approval permission and has access (i.e. are in the access group that the flow has) to the 
			//   execution flow
			//           - to all the users who has can_use_approval permission if the access group property of the flow is empty
			???
		}
		return savedEvent;
	}


	@Override
	@Transactional
	public void restartEventLife(EventLife eventLife) throws ReactionExecutionFlowException {
		// set & save the event 
		Event event = eventLife.getEvent();
		event.setEndDate(null);
		event.setStatus(EventStatusEnum.STARTED);
		Event savedEvent = eventService.save(event);
		
		// set & save the failed event life
		eventLife.setDate(Calendar.getInstance());
		eventLife.setEventStatus(EventStatusEnum.FAILED_AND_RESTARTED);
		eventLife.addToHistory();
		eventLifeService.save(eventLife);
		
		// storing an EventLife record for the next task
		EventLife newEventLife = EventLife.builder()
				   					   .date(Calendar.getInstance())
				   					   .event(savedEvent)
				   					   .task(eventLife.getTask())
				   					   .eventStatus(EventStatusEnum.STARTED)
				   					   .order(eventLife.getOrder() + 1).build();
		eventLife.addToHistory();
		EventLife savedNewEventLife = eventLifeService.save( newEventLife );
		// executing the execute() method of the next task
		eventLife.getTask().execute( savedNewEventLife );
	}


	private boolean isConfirmationNeeded(Event event) {
		Boolean confirmationNeeded = event.getExecutionFlow() != null ? event.getExecutionFlow().getConfirmationNeeded() : event.getErrorDetector().getExecutionFlow().getConfirmationNeeded();
		return confirmationNeeded == null ? false : confirmationNeeded;
	}


	// do final check before the start
	//  1. check if the execution flow is still valid (it was scheduled but meanwhile somebody broke the flow)
	private void doFinalCheck(Event event) throws ReactionExecutionFlowException {
		// reload the execution flow
		ExecutionFlow executionFlow = event.getErrorDetector() != null ? event.getErrorDetector().getExecutionFlow() : event.getExecutionFlow();
		executionFlow = executionFlowService.getExecutionFlow(executionFlow.getId());
		if (ExecutionFlowStatusEnum.INVALID.equals(executionFlow.getStatus())) {
			throw new ReactionRuntimeException("The execution flow (" + executionFlow.getName() + ") is not valid, it cannot be started!");
		}
	}

}
