package org.reaction.engine.scheduling;

import java.util.Calendar;

import org.reaction.common.domain.ScheduledTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.commonj.TimerManagerTaskScheduler;

public class CommonJWorkmanagerScheduler implements Scheduler {

	private static final Logger LOGGER = LoggerFactory.getLogger(CommonJWorkmanagerScheduler.class);
	
	@Autowired
    private TimerManagerTaskScheduler timerManagerTaskScheduler;
	
	public void schedule(ScheduledTask scheduledTask) {
		LOGGER.info("The following task will be scheduled: {}", scheduledTask);
        Runnable task = new ScheduledRunnable(scheduledTask, Calendar.getInstance().getTime());
		timerManagerTaskScheduler.schedule(task, scheduledTask.getScheduledStartDate().getTime());
    }
	
}
