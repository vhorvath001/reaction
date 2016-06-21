package org.reaction.engine.scheduling;

import java.util.Calendar;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledTask;

public interface Scheduler {

	public void schedule(ScheduledTask scheduledTask);
	
}
