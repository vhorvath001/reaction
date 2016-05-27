package org.reaction.engine.persistence.service;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Event;
import org.reaction.common.exception.ReactionWorkflowException;

public interface ErrorSourceService {

	public ErrorSource search(Event event) throws ReactionWorkflowException;
	
}
