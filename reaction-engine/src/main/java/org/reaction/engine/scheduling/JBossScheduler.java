package org.reaction.engine.scheduling;

import java.util.Calendar;
import java.util.Date;

import javax.annotation.Resource;
import javax.enterprise.concurrent.LastExecution;
import javax.enterprise.concurrent.ManagedScheduledExecutorService;
import javax.enterprise.concurrent.Trigger;

import org.reaction.common.domain.ScheduledEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// http://blog.chris-ritchie.com/2013/09/how-to-configure-scheduled-tasks-in-wildfly..html
public class JBossScheduler extends SuperScheduler {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(JBossScheduler.class);
	
	@Resource(lookup="java:jboss/ee/concurrency/scheduler/ReactionScheduledExectutorService")
    private ManagedScheduledExecutorService executorService;
 
	
	public void schedule(ScheduledEvent scheduledEvent) {
		LOGGER.info("The following task will be scheduled: {}", scheduledEvent);
		ScheduledRunnable task = getTask();
		task.setScheduledEvent(scheduledEvent);
		task.setDate(Calendar.getInstance().getTime());
        Trigger trigger = new SingleDateTrigger(scheduledEvent.getScheduledStartDate().getTime());
		executorService.schedule(task, trigger );
	}
	
/**
  * A trigger that only returns a single date.
  */
class SingleDateTrigger implements Trigger {
	
	private Date fireTime;
  
	SingleDateTrigger(Date newDate) {
		fireTime = newDate;
	}

	public Date getNextRunTime(LastExecution lastExecutionInfo, Date taskScheduledTime) {
		if(taskScheduledTime.after(fireTime)) {
			return null;
		}
		return fireTime;
	}

	public boolean skipRun(LastExecution lastExecutionInfo, Date scheduledRunTime) {
		return scheduledRunTime.after(fireTime);
	}
}

}
