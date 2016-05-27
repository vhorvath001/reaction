package org.reaction.engine.persistence.service;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Workflow;
import org.reaction.common.exception.ReactionWorkflowException;

public interface WorkflowService {

	Workflow getWorkflow(ErrorSource errorSource) throws ReactionWorkflowException;

}