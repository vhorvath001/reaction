package org.reaction.engine.scheduling;

import java.util.Calendar;
import java.util.Date;

import javax.annotation.Resource;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledTask;
import org.reaction.engine.scheduling.utils.ScheduledRunnable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.Trigger;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

public class TomcatScheduler implements Scheduler {

	@Autowired
    private ThreadPoolTaskScheduler threadPoolTaskScheduler;
	
	public void schedule(ScheduledTask scheduledTask) {
        Runnable task = new ScheduledRunnable(scheduledTask);
		threadPoolTaskScheduler.schedule(task, scheduledTask.getScheduledStartDate().getTime());
    }
}
