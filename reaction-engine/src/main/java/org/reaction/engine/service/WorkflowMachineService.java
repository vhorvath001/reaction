package org.reaction.engine.service;

import org.reaction.common.domain.Event;
import org.reaction.common.exception.ReactionWorkflowException;

public interface WorkflowMachineService {

	public void startIt(Event event) throws ReactionWorkflowException;
	
}
