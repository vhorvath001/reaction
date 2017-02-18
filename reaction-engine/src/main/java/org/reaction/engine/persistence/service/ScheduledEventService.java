package org.reaction.engine.persistence.service;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.domain.ExecutionFlow;

public interface ScheduledEventService {

	public ScheduledEvent save(ScheduledEvent scheduledEvent);
	
}
