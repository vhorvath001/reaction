package org.reaction.engine.persistence.service.impl;

import java.util.List;

import javax.transaction.Transactional;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.engine.persistence.converter.EventToDomainConverter;
import org.reaction.engine.persistence.converter.EventToEntityConverter;
import org.reaction.engine.persistence.converter.ScheduledEventToDomainConverter;
import org.reaction.engine.persistence.converter.ScheduledEventToEntityConverter;
import org.reaction.engine.persistence.converter.ExecutionFlowToEntityConverter;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledEventEntity;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;
import org.reaction.engine.persistence.repository.EventEntityRepository;
import org.reaction.engine.persistence.repository.ScheduledEventEntityRepository;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryScheduledEventService implements ScheduledEventService {

	
	@Autowired
	private ScheduledEventEntityRepository scheduledEventEntityRepository;
	@Autowired
	private ScheduledEventToEntityConverter<ScheduledEvent, ScheduledEventEntity> scheduledEventToEntityConverter;
	@Autowired
	private ScheduledEventToDomainConverter<ScheduledEventEntity, ScheduledEvent> scheduledEventToDomainConverter;
	
	
	@Override
	@Transactional
	public ScheduledEvent save(ScheduledEvent scheduledEvent) {
		ScheduledEventEntity entity = scheduledEventToEntityConverter.convert(scheduledEvent);
		ScheduledEventEntity savedEntity = scheduledEventEntityRepository.save(entity);
		return scheduledEventToDomainConverter.convert(savedEntity);
	}

}