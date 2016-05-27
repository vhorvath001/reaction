package org.reaction.engine.persistence.service.impl;

import java.util.List;

import javax.transaction.Transactional;

import org.reaction.common.domain.Command;
import org.reaction.common.domain.SuperCommand;
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.converter.TaskToDomainConverter;
import org.reaction.engine.persistence.converter.WorkflowToEntityConverter;
import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.reaction.engine.persistence.repository.TaskEntityRepository;
import org.reaction.engine.persistence.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryTaskService implements TaskService {

	
	@Autowired
	private TaskEntityRepository taskEntityRepository;
	@Autowired
	private TaskToDomainConverter<TaskEntity, Command> taskToDomainConverter;
	@Autowired
	private WorkflowToEntityConverter<Workflow, WorkflowEntity> workflowToEntityConverter;
	
	
	@Override
	@Transactional
	public List<SuperCommand> getNextTask(Long primaryTaskId, Long secondaryTaskId, Long workflowId, Integer order) {
		List<TaskEntity> taskEntities = taskEntityRepository.findNextTask(primaryTaskId, secondaryTaskId, workflowId, order);
		List<SuperCommand> commands = taskToDomainConverter.convertToList(taskEntities);
		
		return commands;
	}


	@Override
	@Transactional
	public SuperCommand getCommandById(Long taskId) {
		TaskEntity taskEntity = taskEntityRepository.findOne(taskId);
		SuperCommand command = taskToDomainConverter.apply(taskEntity);
		
		return command;
	}


	@Override
	@Transactional
	public List<SuperCommand> getByPrimaryTaskOrderBy(Long taskId) {
		TaskEntity taskEntity = taskEntityRepository.findOne(taskId);
		List<TaskEntity> primaries = taskEntityRepository.findByPrimaryTaskEntityOrderByOrderAsc(taskEntity);
		
		return taskToDomainConverter.convertToList(primaries);
	}
	

	@Override
	@Transactional
	public List<SuperCommand> getBySecondaryTaskOrderBy(Long taskId) {
		TaskEntity taskEntity = taskEntityRepository.findOne(taskId);
		List<TaskEntity> primaries = taskEntityRepository.findBySecondaryTaskEntityOrderByOrderAsc(taskEntity);
		
		return taskToDomainConverter.convertToList(primaries);
	}


	@Override
	@Transactional
	public SuperCommand getTopByWorkflowEntityOrderByOrderAsc(Workflow workflow) {
		TaskEntity taskEntity = taskEntityRepository.findTopByWorkflowEntityOrderByOrderAsc( workflowToEntityConverter.convert(workflow) );
		
		return taskToDomainConverter.convert(taskEntity);
	}

}
