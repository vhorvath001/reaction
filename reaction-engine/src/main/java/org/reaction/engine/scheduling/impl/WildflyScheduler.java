package org.reaction.engine.scheduling.impl;

import java.util.Date;
import java.util.concurrent.TimeUnit;

import javax.annotation.Resource;
import javax.enterprise.concurrent.LastExecution;
import javax.enterprise.concurrent.ManagedScheduledExecutorService;
import javax.enterprise.concurrent.Trigger;

import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.domain.Event;
import org.reaction.engine.scheduling.ScheduledRunnable;
import org.reaction.engine.scheduling.SuperScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// http://blog.chris-ritchie.com/2013/09/how-to-configure-scheduled-tasks-in-wildfly..html
public class WildflyScheduler extends SuperScheduler {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(WildflyScheduler.class);
	
	@Resource(lookup="java:jboss/ee/concurrency/scheduler/reaction/scheduled-executor-service")
    private ManagedScheduledExecutorService executorService;
 
	@Override
	public void schedule(Event event) {
		LOGGER.info("The following event will be scheduled: {}", event);
		ScheduledRunnable scheduledRunnable = getTask();
		scheduledRunnable.setEvent(event);
		scheduledRunnable.setDate(event.getStartDate().getTime());
        Trigger trigger = new SingleDateTrigger(event.getStartDate().getTime(), !event.getInitiatedBy().equals(EventInitiatorEnum.BY_SCHEDULER));
		executorService.schedule(scheduledRunnable, trigger );
	}
	
	@Override
	public void schedule(Runnable task, long period) {
		Date startTime = new Date(System.currentTimeMillis() + period);
		executorService.scheduleAtFixedRate(task, period, period, TimeUnit.MILLISECONDS);
	}

/**
  * A trigger that only returns a single date.
  */
class SingleDateTrigger implements Trigger {
	
	private Date fireTime;
	private boolean onlyOnce;
  
	SingleDateTrigger(Date newDate, boolean onlyOnce) {
		fireTime = newDate;
		this.onlyOnce = onlyOnce;
	}

	public Date getNextRunTime(LastExecution lastExecutionInfo, Date taskScheduledTime) {
		if (onlyOnce || lastExecutionInfo != null) {
			return null;
		}
		return fireTime;
	}

	public boolean skipRun(LastExecution lastExecutionInfo, Date scheduledRunTime) {
		return onlyOnce || lastExecutionInfo !=null;
	}
}

}
