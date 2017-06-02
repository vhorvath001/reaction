package org.reaction.engine.persistence.service;

import org.reaction.common.contants.ExecutionFlowStatusEnum;
import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.exception.ReactionExecutionFlowException;

public interface ExecutionFlowService {

	ExecutionFlow getExecutionFlow(ErrorDetector errorDetector) throws ReactionExecutionFlowException;
	
	ExecutionFlow getExecutionFlow(Long executionFlowId);

	void changeStatus(ExecutionFlow executionFlow, ExecutionFlowStatusEnum status);

}