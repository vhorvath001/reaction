package org.reaction.engine.persistence.service;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Workflow;

public interface WorkflowService {

	Workflow getWorkflow(ErrorSource errorSource);

}