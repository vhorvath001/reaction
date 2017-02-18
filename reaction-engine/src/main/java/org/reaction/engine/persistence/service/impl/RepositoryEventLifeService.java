package org.reaction.engine.persistence.service.impl;

import javax.transaction.Transactional;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.engine.persistence.converter.EventLifeToDomainConverter;
import org.reaction.engine.persistence.converter.EventLifeToEntityConverter;
import org.reaction.engine.persistence.converter.EventToEntityConverter;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.EventLifeEntity;
import org.reaction.engine.persistence.repository.EventLifeEntityRepository;
import org.reaction.engine.persistence.service.EventLifeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryEventLifeService implements EventLifeService {

	
	@Autowired
	private EventLifeEntityRepository eventLifeEntityRepository;
	@Autowired
	private EventLifeToDomainConverter<EventLifeEntity, EventLife> eventLifeToDomainConverter;
	@Autowired
	private EventLifeToEntityConverter<EventLifeEntity, EventLife> eventLifeToEntityConverter;
	@Autowired
	private EventToEntityConverter<Event, EventEntity> eventToEntityConverter;
	
	
	@Override
	@Transactional
	public EventLife getEventLife(Long eventLifeId) {
		// searching for the executionFlow in the DB
		EventLifeEntity eventLifeEntity = eventLifeEntityRepository.findOne(eventLifeId);
		EventLife eventLife = eventLifeToDomainConverter.convert(eventLifeEntity);
		
		return eventLife;
	}
	

	@Override
	@Transactional
	public EventLife save(EventLife eventLife) {
		EventLifeEntity entity = eventLifeToEntityConverter.convert(eventLife);
		EventLifeEntity savedEntity = eventLifeEntityRepository.save(entity);
		eventLife.setId(savedEntity.getId());
		return eventLife;
	}

	
	@Override
	@Transactional
	public EventLife getEventLifeByOrderAndEvent(Integer order, Event event) {
		EventEntity eventEntity = eventToEntityConverter.convert(event);
		EventLifeEntity prevEventLifeEntity = eventLifeEntityRepository.findByOrderAndEventEntity(--order, eventEntity );
		return eventLifeToDomainConverter.convert(prevEventLifeEntity);
	}


	@Override
	@Transactional
	public int getCountByEventWhereStatusIsWaitingForOthers(Event latestEvent) {
		EventEntity latestEventEntity = eventToEntityConverter.convert(latestEvent);
		return eventLifeEntityRepository.countByEventEntityAndEventStatus(latestEventEntity, EventStatusEnum.WAITING_FOR_OTHERS);
	}


}