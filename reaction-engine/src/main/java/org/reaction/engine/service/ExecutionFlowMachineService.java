package org.reaction.engine.service;

import org.reaction.common.domain.Event;
import org.reaction.common.exception.ReactionExecutionFlowException;

public interface ExecutionFlowMachineService {

	public void startIt(Event event) throws ReactionExecutionFlowException;
	
}
