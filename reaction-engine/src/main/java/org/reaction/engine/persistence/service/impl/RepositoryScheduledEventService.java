package org.reaction.engine.persistence.service.impl;

import java.util.List;

import javax.transaction.Transactional;

import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.converter.ScheduledEventToDomainConverter;
import org.reaction.engine.persistence.converter.ScheduledEventToEntityConverter;
import org.reaction.engine.persistence.model.ScheduledEventEntity;
import org.reaction.engine.persistence.repository.ScheduledEventEntityRepository;
import org.reaction.engine.persistence.service.ScheduledEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class RepositoryScheduledEventService implements ScheduledEventService {

	
	@Autowired
	private ScheduledEventEntityRepository scheduledEventEntityRepository;
	@Autowired
	private ScheduledEventToEntityConverter<ScheduledEventEntity, ScheduledEvent> scheduledEventToEntityConverter;
	@Autowired
	private ScheduledEventToDomainConverter<ScheduledEvent, ScheduledEventEntity> scheduledEventToDomainConverter;
	
	
	@Override
	@Transactional
	public ScheduledEvent save(ScheduledEvent d) {
		ScheduledEventEntity e = scheduledEventToEntityConverter.convert(d);
		return scheduledEventToDomainConverter.convert(scheduledEventEntityRepository.save(e));
	}


	@Override
	@Transactional
	public boolean isTaskExecuted(ScheduledEvent d) {
		List<ScheduledEventEntity> scheduledEventEntities = scheduledEventEntityRepository.getTaskNotBeingExecuted(d.getId());
		if (scheduledEventEntities.size() > 1) {
			throw new ReactionRuntimeException("There are more than one record for a ScheduledEvent (id="+d.getId()+") where is_started = 'false'!");
		} else {
			return scheduledEventEntities.size() == 0;
		}
	}


	@Override
	@Transactional
	public List<ScheduledEvent> getTasksNotBeingExecuted() {
		List<ScheduledEventEntity> scheduledEventEntities = scheduledEventEntityRepository.getTasksNotBeingExecuted();
		return scheduledEventToDomainConverter.convertToList(scheduledEventEntities);
	}


	@Override
	@Transactional
	public void delete(ScheduledEvent d) {
		scheduledEventEntityRepository.delete(d.getId());
	}


	@Override
	@Transactional
	public ScheduledEvent getScheduledEvent(Long id) {
		ScheduledEventEntity scheduledEventEntity = scheduledEventEntityRepository.findOne(id);
		return scheduledEventToDomainConverter.convert(scheduledEventEntity);
	}

}
