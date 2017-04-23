package org.reaction.engine.scheduling;

import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

import javax.transaction.Transactional;

import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledExecutionFlow;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledExecutionFlowService;
import org.reaction.engine.service.ExecutionFlowMachineService;
import org.reaction.engine.utils.ErrorHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.support.CronSequenceGenerator;

public class ScheduledRunnable implements Runnable {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(ScheduledRunnable.class);

	Event event = null;
	Date date = null;
	
	@Autowired
	private ExecutionFlowMachineService executionFlowMachineService;
	@Autowired
	private ScheduledExecutionFlowService scheduledExecutionFlowService;
	@Autowired
	private ErrorHandler errorHandler;
	@Autowired
	private EventService eventService;
	@Autowired
	private Scheduler scheduler;
	
	
	@Transactional
	@Override
	public void run() {
		LOGGER.info("Starting the scheduled event! {}", event);
		try {
			// check if the scheduled execution flow was descheduled then the scheduled event mustn't be started
			if (event.getScheduledExecutionFlow() != null) {
				ScheduledExecutionFlow currentScheduledExecutionFlow = scheduledExecutionFlowService.getScheduledExecutionFlow(event.getScheduledExecutionFlow().getId());
				if (!currentScheduledExecutionFlow.getScheduledAlready()) {
					LOGGER.warn("The scheduled event (id={}) cannot be started as the scheduled execution flow (name={}, id={}) was stopped meanwhile (Already scheduled = false)!", 
							event.getId(), currentScheduledExecutionFlow.getName(), currentScheduledExecutionFlow.getId() );
					LOGGER.warn("Also the event won't be rescheduled!");
					return;
				}
				event.setScheduledExecutionFlow(currentScheduledExecutionFlow);
			}
			
			// using SELECT .. FOR UPDATE to check if this task hasn't been executed yet (important in clustered environment)
			if (eventService.isScheduledEventExecuted(event)) {
				LOGGER.warn("The scheduled event (id={} has been already executed (likely by another node in the cluster)!", event.getId());
				return;
			}
			
			// ok, so the followings have to be done:
			//   1. create a next scheduledEvent (and event) and schedule it with the next date
			//   2. start the current scheduledEvent (event)
			
			// updating the isStarted of ScheduledTask to true
			event.setStarted(true);
			eventService.save(event);
			
			// there will be a next event if it comes from the scheduler and not scheduled by the maintenance window
			if (event.getInitiatedBy().equals( EventInitiatorEnum.BY_SCHEDULER )) {
				// A new event and scheduledEvent record has to be inserted to the ScheduledTask with the next date
				//       calculating the future date when the execution flow will run
				CronSequenceGenerator cronSequenceGenerator = new CronSequenceGenerator(event.getScheduledExecutionFlow().getCronExpression());
				Calendar next = Calendar.getInstance();
				next.setTime(cronSequenceGenerator.next(date));
				//       event
				Event nextEvent = Event.builder()
									   .identifier(UUID.randomUUID().toString())
									   .initiatedBy(EventInitiatorEnum.BY_SCHEDULER)
									   .status(EventStatusEnum.SCHEDULED)
									   .startDate(next)
									   .started(false)
									   .executionFlow(event.getExecutionFlow())
									   .scheduledExecutionFlow(event.getScheduledExecutionFlow()).build();
				Event savedNextEvent = eventService.save(nextEvent);
				LOGGER.debug("The following Event is saved: \n{}", savedNextEvent);
	
				// schedule the next scheduledEvent only if it has to (ie. it comes from the scheduled and not scheduled by maintenance window)
				scheduler.schedule(savedNextEvent);
			}
		} catch (Throwable t) {
			LOGGER.error("Error occured when starting the scheduled event!", t);
			LOGGER.info("{}", event);
			// set the 'started' to true otherwise it will be scheduled again
			event.setStarted(true);
			eventService.save(event);
			// handle the error
			errorHandler.handleError(event, t);
			// altering the scheduled execution flow: not scheduled anymore and set the error message
			if (event.getScheduledExecutionFlow() != null) {
				ScheduledExecutionFlow scheduledExecutionFlow = event.getScheduledExecutionFlow();
				LOGGER.warn("Due to the error the scheduled execution flow (scheduled execution flow id="+scheduledExecutionFlow.getId()+") will be stopped!");
				scheduledExecutionFlow.setScheduledAlready(false);
				scheduledExecutionFlow.setErrorAtLastRun(t.getMessage());
				scheduledExecutionFlowService.save(scheduledExecutionFlow);
			}
			return;
		}
		
		// start the executionFlow
		try {
			executionFlowMachineService.startIt(event);
		} catch (Throwable t) {
			LOGGER.error("Error occured when starting the scheduled event!", t);
			LOGGER.info("{}", event);
			errorHandler.handleError(event, t);
		}
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public Event getEvent() {
		return event;
	}

	public void setEvent(Event event) {
		this.event = event;
	}

}