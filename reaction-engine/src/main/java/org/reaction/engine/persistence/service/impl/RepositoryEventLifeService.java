package org.reaction.engine.persistence.service.impl;

import javax.transaction.Transactional;

import org.reaction.common.domain.EventLife;
import org.reaction.engine.persistence.converter.EventLifeToDomainConverter;
import org.reaction.engine.persistence.converter.EventLifeToEntityConverter;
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
	
	
	@Override
	@Transactional
	public EventLife getEventLife(Long eventLifeId) {
		// searching for the workflow in the DB
		EventLifeEntity eventLifeEntity = eventLifeEntityRepository.findOne(eventLifeId);
		EventLife eventLife = eventLifeToDomainConverter.convert(eventLifeEntity);
		
		return eventLife;
	}
	

	@Override
	@Transactional
	public EventLife save(EventLife eventLife) {
		EventLifeEntity entity = eventLifeToEntityConverter.convert(eventLife);
		EventLifeEntity savedEntity = eventLifeEntityRepository.save(entity);
		return eventLifeToDomainConverter.convert(savedEntity);
	}

}