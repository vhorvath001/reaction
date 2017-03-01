package org.reaction.engine.persistence.service.impl;

import java.util.List;

import javax.transaction.Transactional;

import org.reaction.common.domain.Command;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.domain.SuperCommand;
import org.reaction.engine.persistence.converter.ExecutionFlowToEntityConverter;
import org.reaction.engine.persistence.converter.TaskToDomainConverter;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;
import org.reaction.engine.persistence.model.TaskEntity;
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
	private ExecutionFlowToEntityConverter<ExecutionFlow, ExecutionFlowEntity> executionFlowToEntityConverter;
	
	
	@Override
	@Transactional
	public List<SuperCommand> getNextTask(Long primaryTaskId, Long secondaryTaskId, Long executionFlowId, Integer order) {
		List<TaskEntity> taskEntities = taskEntityRepository.findNextTask(primaryTaskId, secondaryTaskId, executionFlowId, order);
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
	public SuperCommand getTopByExecutionFlowEntityOrderByOrderAsc(ExecutionFlow executionFlow) {
		TaskEntity taskEntity = taskEntityRepository.findTopByExecutionFlowEntityOrderByOrderAsc( executionFlowToEntityConverter.convert(executionFlow) );
		
		return taskToDomainConverter.convert(taskEntity);
	}

}
