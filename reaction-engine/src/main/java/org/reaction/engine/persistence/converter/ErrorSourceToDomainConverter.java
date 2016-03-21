package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.springframework.beans.factory.annotation.Autowired;

public class ErrorSourceToDomainConverter<A, B> implements SuperConverter<ErrorSourceEntity, ErrorSource> {

	
	@Autowired
	private WorkflowToDomainConverter<WorkflowEntity, Workflow> workflowToDomainConverter;

	
	@Override
	public ErrorSource apply(ErrorSourceEntity e) {
		ErrorSource d = ErrorSource.builder()
				                   .host(e.getHost())
				                   .errorName(e.getErrorName())
				                   .system(e.getSystem())
				                   .message(e.getMessage())
				                   .id(e.getId())
				                   .workflow(workflowToDomainConverter.convert(e.getWorkflowEntity())).build();
		return d;
	}


}
