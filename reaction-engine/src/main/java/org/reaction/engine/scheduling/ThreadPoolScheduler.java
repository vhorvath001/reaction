package org.reaction.engine.scheduling;

import java.util.Calendar;

import org.reaction.common.domain.ScheduledEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

public class ThreadPoolScheduler extends SuperScheduler {

	private static final Logger LOGGER = LoggerFactory.getLogger(ThreadPoolScheduler.class);
	
	@Autowired
    private ThreadPoolTaskScheduler threadPoolTaskScheduler;
	
	public void schedule(ScheduledEvent scheduledEvent) {
		LOGGER.info("The following event will be scheduled: {}", scheduledEvent);
		ScheduledRunnable task = getTask();
		task.setScheduledEvent(scheduledEvent);
		task.setDate(Calendar.getInstance().getTime());
		threadPoolTaskScheduler.schedule(task, scheduledEvent.getScheduledStartDate().getTime());
    }
}
