package org.reaction.engine.persistence.service;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Workflow;

public interface WorkflowEntityService {

	Workflow getWorkflow(ErrorSource errorSource);

}