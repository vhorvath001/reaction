package org.reaction.engine.service;

import org.reaction.common.domain.Event;
import org.reaction.common.exception.ReactionWorkflowException;

public interface EventMachineService {

	
	public void processEvent(Event event) throws ReactionWorkflowException;
	
}
