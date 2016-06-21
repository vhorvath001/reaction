package org.reaction.engine.scheduling;

import java.util.Calendar;
import java.util.Date;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledTask;
import org.reaction.engine.scheduling.utils.ScheduledRunnable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jca.work.WorkManagerTaskExecutor;
import org.springframework.scheduling.commonj.TimerManagerTaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

public class WebLogicSphereScheduler implements Scheduler {

	@Autowired
    private TimerManagerTaskScheduler timerManagerTaskScheduler;
	
	public void schedule(ScheduledTask scheduledTask) {
        Runnable task = new ScheduledRunnable(scheduledTask);
		timerManagerTaskScheduler.schedule(task, scheduledTask.getScheduledStartDate().getTime());
    }
	
}
