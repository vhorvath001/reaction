package org.reaction.engine.scheduling;

import org.reaction.common.domain.ScheduledTask;

public interface Scheduler {

	public void schedule(ScheduledTask scheduledTask);
	
}
