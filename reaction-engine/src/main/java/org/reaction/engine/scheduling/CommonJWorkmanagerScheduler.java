package org.reaction.engine.scheduling;

import java.util.Calendar;

import org.reaction.common.domain.ScheduledEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.commonj.TimerManagerTaskScheduler;

public class CommonJWorkmanagerScheduler implements Scheduler {

	private static final Logger LOGGER = LoggerFactory.getLogger(CommonJWorkmanagerScheduler.class);
	
	@Autowired
    private TimerManagerTaskScheduler timerManagerTaskScheduler;
	
	public void schedule(ScheduledEvent scheduledEvent) {
		LOGGER.info("The following task will be scheduled: {}", scheduledEvent);
        Runnable task = new ScheduledRunnable(scheduledEvent, Calendar.getInstance().getTime());
		timerManagerTaskScheduler.schedule(task, scheduledEvent.getScheduledStartDate().getTime());
    }
	
}
