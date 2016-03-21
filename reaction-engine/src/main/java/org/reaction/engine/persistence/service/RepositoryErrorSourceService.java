package org.reaction.engine.persistence.service;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.transaction.Transactional;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Command;
import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.engine.persistence.converter.ErrorSourceToDomainConverter;
import org.reaction.engine.persistence.converter.EventLifeToEntityConverter;
import org.reaction.engine.persistence.converter.EventToEntityConverter;
import org.reaction.engine.persistence.converter.TaskToDomainConverter;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.EventLifeEntity;
import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.reaction.engine.persistence.repository.ErrorSourceEntityRepository;
import org.reaction.engine.persistence.repository.EventEntityRepository;
import org.reaction.engine.persistence.repository.EventLifeEntityRepository;
import org.reaction.engine.persistence.repository.TaskEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class RepositoryErrorSourceService implements ErrorSourceService {

	
	@Resource
	private ErrorSourceEntityRepository errorSourceEntityRepository;
	@Resource
	private EventEntityRepository eventEntityRepository;
	@Resource
	private EventLifeEntityRepository eventLifeEntityRepository;
	@Resource
	private TaskEntityRepository taskEntityRepository;
	@Autowired
	private ErrorSourceToDomainConverter<ErrorSourceEntity, ErrorSource> errorSourceToDomainConverter;
	@Autowired
	private EventToEntityConverter<Event, EventEntity> eventToEntityConverter;
	@Autowired
	private EventLifeToEntityConverter<Event, EventEntity> eventLifeToEntityConverter;
	@Autowired
	private TaskToDomainConverter<TaskEntity, Command> taskToDomainConverter;

	
	@Override
	@Transactional
	public void search(Event event) {
		// loading the error source records from the database
		List<ErrorSource> errorSources = errorSourceToDomainConverter.convertToList( errorSourceEntityRepository.findByHost(event.getHost()) );
		// finding the errorSource by regular expression
		errorSources = errorSources.stream()
		                           .filter(d -> event.getMessage().matches(d.getMessage()))
		                           .collect(Collectors.toList());
		if (errorSources.size() > 1) {
			throw new RuntimeException("More than one error source record can handle the incoming event!");
		} else if (errorSources.size() == 0) {
			// TODO what should be done if no record is found???
		} else {
			// storing an EventEntity
			ErrorSource errorSource = errorSources.get(0);
			event.setErrorSource(errorSource);
			event.setIdentifier(UUID.randomUUID().toString());
			eventEntityRepository.save( eventToEntityConverter.convert(event) );
			// querying the first task in the workflow
			WorkflowEntity workflowEntity = WorkflowEntity.builder()
                                                          .id(errorSource.getWorkflow().getId()).build();
			TaskEntity taskEntity = taskEntityRepository.findTopByWorkflowEntityOrderByOrderAsc( workflowEntity );
			if (taskEntity != null) {
				Command command = taskToDomainConverter.convert(taskEntity);
				// and storing an eventLifeEntity
				EventLife eventLife = EventLife.builder()
											   .date(Calendar.getInstance())
											   .event(event)
											   .task(command)
											   .eventStatus(EventStatusEnum.BEFORE_START)
											   .order(0).build();
				EventLifeEntity eventLifeEntity = eventLifeEntityRepository.save( eventLifeToEntityConverter.convert(eventLife) );
				// starting the first task of the workflow
				command.execute(eventLifeEntity.getId());
			} else {
				LOGGER.warn("The workflow doesn't contain any task to be executed! id = {}", errorSource.getWorkflow().getId());
			}
		}
	}
	
	
}
