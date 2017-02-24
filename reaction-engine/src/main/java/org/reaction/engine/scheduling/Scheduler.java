package org.reaction.engine.scheduling;

import org.reaction.common.domain.ScheduledEvent;

public interface Scheduler {

	public void schedule(ScheduledEvent scheduledEvent);
	
}
