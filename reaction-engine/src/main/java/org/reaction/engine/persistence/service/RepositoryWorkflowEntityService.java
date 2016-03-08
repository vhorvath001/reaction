package org.reaction.engine.persistence.service;

import javax.annotation.Resource;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.converter.SuperConverter;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.reaction.engine.persistence.repository.WorkflowEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryWorkflowEntityService {

	
	@Resource
	private WorkflowEntityRepository workflowEntityRepository;
	@Autowired
	private SuperConverter<WorkflowEntity, Workflow> converter;
	
	
	public Workflow getWorkflow(ErrorSource errorSource) {
		// searching for the workflow in the DB
		WorkflowEntity workflowEntity = workflowEntityRepository.findByErrorNameAndSystem(errorSource.getErrorName(), errorSource.getSystem());
		Workflow workflow = converter.convertToDomain(workflowEntity);
		
		return workflow;
	}
	
}
