package org.reaction.engine.persistence.service;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledExecutionFlow;
import org.reaction.common.domain.ExecutionFlow;

public interface ScheduledExecutionFlowService {

	public ScheduledExecutionFlow save(ScheduledExecutionFlow scheduledExecutionFlow);
	
}
