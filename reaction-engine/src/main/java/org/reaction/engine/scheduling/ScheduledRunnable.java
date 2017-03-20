package org.reaction.engine.scheduling;

import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

import javax.transaction.Transactional;

import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledEventService;
import org.reaction.engine.service.ExecutionFlowMachineService;
import org.reaction.engine.utils.ErrorHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.support.CronSequenceGenerator;

public class ScheduledRunnable implements Runnable {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(ScheduledRunnable.class);

	ScheduledEvent scheduledEvent = null;
	Date date = null;
	
	@Autowired
	private ExecutionFlowMachineService executionFlowMachineService;
	@Autowired
	private ScheduledEventService scheduledEventService;
	@Autowired
	private ErrorHandler errorHandler;
	@Autowired
	private EventService eventService;
	@Autowired
	private Scheduler scheduler;
	
	
	public ScheduledRunnable(ScheduledEvent scheduledEvent, Date date) {
		this.scheduledEvent = scheduledEvent;
		this.date = date;
	}
	
	
	@Transactional
	@Override
	public void run() {
		LOGGER.info("Starting the scheduled task! {}", scheduledEvent);
		try {
			// using SELECT .. FOR UPDATE to check if this task hasn't been executed yet (important in clustered environment)
			if (scheduledEventService.isTaskExecuted(scheduledEvent)) {
				LOGGER.warn("The ScheduledEvent (id={} has been already executed (likely by another node in the cluster)!", scheduledEvent.getId());
				return;
			}
			
			// ok, so the followings have to be done:
			//   1. start the current scheduledEvent (event)
			//   2. create a next scheduledEvent (and event) and schedule it with the next date
			
			// updating the isStarted of ScheduledTask to true
			scheduledEvent.setIsStarted(true);
			scheduledEventService.save(scheduledEvent);
			
			// there will be a next event if it comes from the scheduler and not scheduled by the maintenance window
			if (scheduledEvent.getEvent().getInitiatedBy().equals( EventInitiatorEnum.BY_SCHEDULER )) {
				// A new event and scheduledEvent record has to be inserted to the ScheduledTask with the next date
				//       calculating the future date when the execution flow will run
				CronSequenceGenerator cronSequenceGenerator = new CronSequenceGenerator(scheduledEvent.getEvent().getScheduledExecutionFlow().getCronExpression());
				Calendar next = Calendar.getInstance();
				next.setTime(cronSequenceGenerator.next(date));
				//       event
				Event nextEvent = Event.builder()
									   .identifier(UUID.randomUUID().toString())
									   .initiatedBy(EventInitiatorEnum.BY_SCHEDULER)
									   .status(EventStatusEnum.SCHEDULED)
									   .startDate(next)
									   .executionFlow(scheduledEvent.getEvent().getExecutionFlow())
									   .scheduledExecutionFlow(scheduledEvent.getEvent().getScheduledExecutionFlow()).build();
				Event savedNextEvent = eventService.save(nextEvent);
				LOGGER.debug("The following Event is saved: \n{}", savedNextEvent);
				//       scheduledEvent
				ScheduledEvent nextScheduledEvent = ScheduledEvent.builder().scheduledStartDate(next)
																			.isStarted(false)
																			.event(savedNextEvent).build();
				ScheduledEvent storedNextScheduledEvent = scheduledEventService.save(nextScheduledEvent);
				LOGGER.debug("The following ScheduledTask is saved: \n{}", storedNextScheduledEvent);
	
				// schedule the next scheduledEvent only if it has to (ie. it comes from the scheduled and not scheduled by maintenance window)
				scheduler.schedule(storedNextScheduledEvent);
			}
			
			// start the executionFlow
			executionFlowMachineService.startIt(scheduledEvent.getEvent());
		} catch (Throwable t) {
			LOGGER.error("Error occured when processing the event!", t);
			errorHandler.handleError(scheduledEvent.getEvent(), t);
		}
	}

}