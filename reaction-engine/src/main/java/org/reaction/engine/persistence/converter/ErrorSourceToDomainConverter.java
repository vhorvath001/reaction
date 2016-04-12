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
		if (e == null) {
			return null;
		}
		ErrorSource d = ErrorSource.builder()
				                   .errorName(e.getErrorName())
				                   .message(e.getMessage())
				                   .id(e.getId())
				                   .workflow(workflowToDomainConverter.convert(e.getWorkflowEntity()))
				                   .system(e.g)
				                   .build();
		return d;
	}


}
