package org.reaction.engine.persistence.service;

import javax.annotation.Resource;
import javax.transaction.Transactional;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.converter.WorkflowToDomainConverter;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.reaction.engine.persistence.repository.WorkflowEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryWorkflowEntityService implements WorkflowEntityService {

	
	@Resource
	private WorkflowEntityRepository workflowEntityRepository;
	@Autowired
	private WorkflowToDomainConverter<WorkflowEntity, Workflow> converter;
	
	
	@Override
	@Transactional
	public Workflow getWorkflow(ErrorSource errorSource) {
		// searching for the workflow in the DB
		WorkflowEntity workflowEntity = workflowEntityRepository.findByErrorNameAndSystem(errorSource.getErrorName(), errorSource.getSystem());
		Workflow workflow = converter.convert(workflowEntity);
		
		return workflow;
	}
	
}
