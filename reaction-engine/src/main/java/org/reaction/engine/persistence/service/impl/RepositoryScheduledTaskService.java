package org.reaction.engine.persistence.service.impl;

import java.util.List;

import javax.transaction.Transactional;

import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.common.domain.ScheduledTask;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.converter.CommandsToBeExecutedToDomainConverter;
import org.reaction.engine.persistence.converter.CommandsToBeExecutedToEntityConverter;
import org.reaction.engine.persistence.converter.ScheduledTaskToDomainConverter;
import org.reaction.engine.persistence.converter.ScheduledTaskToEntityConverter;
import org.reaction.engine.persistence.model.CommandsToBeExecutedEntity;
import org.reaction.engine.persistence.model.ScheduledTaskEntity;
import org.reaction.engine.persistence.repository.CommandsToBeExecutedEntityRepository;
import org.reaction.engine.persistence.repository.ScheduledTaskEntityRepository;
import org.reaction.engine.persistence.service.CommandsToBeExecutedService;
import org.reaction.engine.persistence.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class RepositoryScheduledTaskService implements ScheduledTaskService {

	
	@Autowired
	private ScheduledTaskEntityRepository scheduledTaskEntityRepository;
	@Autowired
	private ScheduledTaskToEntityConverter<ScheduledTaskEntity, ScheduledTask> scheduledTaskToEntityConverter;
	@Autowired
	private ScheduledTaskToDomainConverter<ScheduledTask, ScheduledTaskEntity> scheduledTaskToDomainConverter;
	
	
	@Override
	@Transactional
	public ScheduledTask save(ScheduledTask d) {
		ScheduledTaskEntity e = scheduledTaskToEntityConverter.convert(d);
		return scheduledTaskToDomainConverter.convert(scheduledTaskEntityRepository.save(e));
	}


	@Override
	public boolean isTaskExecuted(ScheduledTask d) {
		List<ScheduledTaskEntity> scheduledTaskEntities = scheduledTaskEntityRepository.getTaskNotBeingExecuted(d.getId());
		if (scheduledTaskEntities.size() > 1) {
			throw new ReactionRuntimeException("There are more than one record for a ScheduledTask (id="+d.getId()+") where is_started = 'false'!");
		} else {
			return scheduledTaskEntities.size() == 0;
		}
	}


	@Override
	public List<ScheduledTask> getTasksNotBeingExecuted() {
		List<ScheduledTaskEntity> scheduledTaskEntities = scheduledTaskEntityRepository.getTasksNotBeingExecuted();
		return scheduledTaskToDomainConverter.convertToList(scheduledTaskEntities);
	}


}
