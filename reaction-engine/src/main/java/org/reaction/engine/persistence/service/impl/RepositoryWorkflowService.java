package org.reaction.engine.persistence.service.impl;

import javax.transaction.Transactional;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Workflow;
import org.reaction.common.exception.ReactionWorkflowException;
import org.reaction.engine.persistence.converter.WorkflowToDomainConverter;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.reaction.engine.persistence.repository.ErrorSourceEntityRepository;
import org.reaction.engine.persistence.service.WorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryWorkflowService implements WorkflowService {

	
	@Autowired
	private ErrorSourceEntityRepository errorSourceEntityRepository;
	@Autowired
	private WorkflowToDomainConverter<WorkflowEntity, Workflow> converter;
	
	
	@Override
	@Transactional
	public Workflow getWorkflow(ErrorSource errorSource) throws ReactionWorkflowException {
		// searching for the workflow in the DB
		ErrorSourceEntity errorSourceEntity = errorSourceEntityRepository.findByErrorNameAndSystem(errorSource.getErrorName(), errorSource.getSystem().getName());
		if (errorSourceEntity.getWorkflowEntity() == null) {
			throw new ReactionWorkflowException("The ErrorSource entity doesn't have a joined Workflow entity!");
		}
		Workflow workflow = converter.convert(errorSourceEntity.getWorkflowEntity());
		
		return workflow;
	}
	
}
