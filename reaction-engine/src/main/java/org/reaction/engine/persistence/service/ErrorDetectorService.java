package org.reaction.engine.persistence.service;

import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.exception.ReactionExecutionFlowException;

public interface ErrorDetectorService {

	public ErrorDetector search(Event event) throws ReactionExecutionFlowException;
	
}
