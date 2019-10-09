package org.reaction.engine.persistence.service;

import java.util.List;

import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.exception.ReactionExecutionFlowException;

public interface ErrorDetectorService {

	public ErrorDetector search(Event event, Long systmId) throws ReactionExecutionFlowException;
	
	public List<ErrorDetector> getErrorDetectorsBySystemdIds(List<Long> ids);

	ErrorDetector getErrorDetectorById(Long id);
	
}
