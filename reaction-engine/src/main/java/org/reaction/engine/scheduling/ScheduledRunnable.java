package org.reaction.engine.scheduling;

import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

import javax.transaction.Transactional;

import org.reaction.common.contants.EventTypeEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledTask;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledEventService;
import org.reaction.engine.persistence.service.ScheduledTaskService;
import org.reaction.engine.service.ExecutionFlowMachineService;
import org.reaction.engine.utils.ErrorHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.support.CronSequenceGenerator;

public class ScheduledRunnable implements Runnable {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(ScheduledRunnable.class);

	ScheduledTask scheduledTask = null;
	Date date = null;
	@Autowired
	private ExecutionFlowMachineService executionFlowMachineService;
	@Autowired
	private ScheduledTaskService scheduledTaskService;
	@Autowired
	private ErrorHandler errorHandler;
	@Autowired
	private EventService eventService;
	
	
	public ScheduledRunnable(ScheduledTask scheduledTask, Date date) {
		this.scheduledTask = scheduledTask;
		this.date = date;
	}
	
	
	@Transactional
	@Override
	public void run() {
		LOGGER.info("Starting the scheduled task! {}", scheduledTask);
		try {
			// using SELECT .. FOR UPDATE to check if this task hasn't been executed yet (important in clustered environment)
			if (scheduledTaskService.isTaskExecuted(scheduledTask)) {
				LOGGER.warn("The ScheduledTask (id={} has been already executed (likely by another node in the cluster)!", scheduledTask.getId());
				return;
			}
			
			// updating the isStarted of ScheduledTask to true
			scheduledTask.setIsStarted(true);
			scheduledTaskService.save(scheduledTask);
			
			// if the event is a SCHEDULED event then a new record has to be inserted to the ScheduledTask with the next date
			// creating an Event and store it
			Event event = Event.builder()
							   .identifier(UUID.randomUUID().toString())
							   .eventType(EventTypeEnum.SCHEDULED)
							   .executionFlow(scheduledTask.getEvent().getExecutionFlow())
							   .scheduledEvent(scheduledTask.getEvent().getScheduledEvent()).build();
			Event savedEvent = eventService.save(event);
			LOGGER.debug("The following Event is saved: \n{}", savedEvent);

			// storing the executionFlow into the DB
			CronSequenceGenerator cronSequenceGenerator = new CronSequenceGenerator(scheduledTask.getEvent().getScheduledEvent().getCronExpression());
			Calendar next = Calendar.getInstance();
			next.setTime(cronSequenceGenerator.next(date));
			ScheduledTask scheduledTask = ScheduledTask.builder().scheduledStartDate(next)
																 .isStarted(false)
																 .event(savedEvent).build();
			ScheduledTask storedScheduledTask = scheduledTaskService.save(scheduledTask);
			LOGGER.debug("The following ScheduledTask is saved: \n{}", storedScheduledTask);
			
			// start the executionFlow
			executionFlowMachineService.startIt(storedScheduledTask.getEvent());
		} catch (Throwable t) {
			LOGGER.error("Error happened when processing the event!", t);
			errorHandler.handleError(scheduledTask.getEvent(), t);
		}
	}

}