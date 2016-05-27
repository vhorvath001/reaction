package org.reaction.engine.persistence.service.impl;

import java.util.List;

import javax.transaction.Transactional;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.converter.EventToDomainConverter;
import org.reaction.engine.persistence.converter.EventToEntityConverter;
import org.reaction.engine.persistence.converter.WorkflowToEntityConverter;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.reaction.engine.persistence.repository.EventEntityRepository;
import org.reaction.engine.persistence.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryEventService implements EventService {

	
	@Autowired
	private EventEntityRepository eventEntityRepository;
	@Autowired
	private EventToEntityConverter<Event, EventEntity> eventToEntityConverter;
	@Autowired
	private EventToDomainConverter<EventEntity, Event> eventToDomainConverter;
	@Autowired
	private WorkflowToEntityConverter<WorkflowEntity, Workflow> workflowToEntityConverter;
	
	
	@Override
	@Transactional
	public Event save(Event event) {
		EventEntity entity = eventToEntityConverter.convert(event);
		EventEntity savedEntity = eventEntityRepository.save(entity);
		return eventToDomainConverter.convert(savedEntity);
	}


	@Override
	@Transactional
	public Event getLatestFinishedEventByWorkflow(Workflow workflow) {
		WorkflowEntity workflowEntity = workflowToEntityConverter.convert(workflow);
		List<EventEntity> latestEventEntities = eventEntityRepository.findLatestFinishedEventEntityByWorkflow(workflowEntity);
		if (latestEventEntities.size() == 0) {
			return null;
		} else {
			return eventToDomainConverter.convert(latestEventEntities.get(0));
		}
	}


	@Override
	@Transactional
	public Event getLatestEventByWorkflow(Workflow workflow) {
		WorkflowEntity workflowEntity = workflowToEntityConverter.convert(workflow);
		List<EventEntity> latestEventEntities = eventEntityRepository.findLatestEventEntityByWorkflow(workflowEntity);
		if (latestEventEntities.size() == 0) {
			return null;
		} else {
			return eventToDomainConverter.convert(latestEventEntities.get(0));
		}
	}

}