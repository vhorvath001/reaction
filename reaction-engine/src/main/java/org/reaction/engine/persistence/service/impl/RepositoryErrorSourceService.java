package org.reaction.engine.persistence.service.impl;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.SuperCommand;
import org.reaction.engine.persistence.converter.ErrorSourceToDomainConverter;
import org.reaction.engine.persistence.converter.EventLifeToDomainConverter;
import org.reaction.engine.persistence.converter.EventLifeToEntityConverter;
import org.reaction.engine.persistence.converter.EventToDomainConverter;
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
import org.reaction.engine.persistence.service.ErrorSourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryErrorSourceService implements ErrorSourceService {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(RepositoryErrorSourceService.class);
	
	@Autowired
	private ErrorSourceEntityRepository errorSourceEntityRepository;
	@Autowired
	private EventEntityRepository eventEntityRepository;
	@Autowired
	private EventLifeEntityRepository eventLifeEntityRepository;
	@Autowired
	private TaskEntityRepository taskEntityRepository;
	@Autowired
	private ErrorSourceToDomainConverter<ErrorSourceEntity, ErrorSource> errorSourceToDomainConverter;
	@Autowired
	private EventToEntityConverter<Event, EventEntity> eventToEntityConverter;
	@Autowired
	private EventToDomainConverter<EventEntity, Event> eventToDomainConverter;	
	@Autowired
	private EventLifeToEntityConverter<Event, EventEntity> eventLifeToEntityConverter;
	@Autowired
	private EventLifeToDomainConverter<Event, EventEntity> eventLifeToDomainConverter;
	@Autowired
	private TaskToDomainConverter<TaskEntity, SuperCommand> taskToDomainConverter;

	
	@Override
	@Transactional
	public String search(Event event) {
		// loading the error source records from the database
		List<ErrorSource> errorSources = errorSourceToDomainConverter.convertToList( errorSourceEntityRepository.findByHost(event.getHost()) );
		// finding the errorSource by regular expression
//		errorSources = errorSources.stream()
//		                           .filter(d -> event.getMessage().matches(d.getMessage()))
//		                           .collect(Collectors.toList());
		errorSources = errorSources.stream()
								   .filter(errorSource -> Pattern.compile(errorSource.getMessage()).matcher(event.getMessage()).find() )
								   .collect(Collectors.toList());
		if (errorSources.size() > 1) {
			throw new RuntimeException("More than one error source record can handle the incoming event!");
		} else if (errorSources.size() == 0) {
			LOGGER.debug("No ErrorSource record has been found for the incoming event!");
			// TODO what should be done if no record is found???
		} else {
			// storing an EventEntity
			ErrorSource errorSource = errorSources.get(0);
			event.setErrorSource(errorSource);
			event.setIdentifier(UUID.randomUUID().toString());
			EventEntity eventEntity = eventEntityRepository.save( eventToEntityConverter.convert(event) );
			LOGGER.debug("The following EvenEntity is saved: {}", eventEntity);
			// querying the first task in the workflow
			WorkflowEntity workflowEntity = WorkflowEntity.builder()
                                                          .id(errorSource.getWorkflow().getId()).build();
			TaskEntity taskEntity = taskEntityRepository.findTopByWorkflowEntityOrderByOrderAsc( workflowEntity );
			LOGGER.debug("The following TaskEntity has been found with findTopByWorkflowEntityOrderByOrderAsc: {}", taskEntity);
			if (taskEntity != null) {
				SuperCommand command = taskToDomainConverter.convert(taskEntity);
				// and storing an eventLifeEntity
				EventLife eventLife = EventLife.builder()
											   .date(Calendar.getInstance())
											   .event(eventToDomainConverter.convert(eventEntity))
											   .task(command)
											   .eventStatus(EventStatusEnum.BEFORE_START)
											   .order(0).build();
				EventLifeEntity eventLifeEntity = eventLifeEntityRepository.save( eventLifeToEntityConverter.convert(eventLife) );
				LOGGER.debug("The following EvenEntity is saved: {}", eventLifeEntity);
				// starting the first task of the workflow
				command.execute( eventLifeToDomainConverter.convert( eventLifeEntity) );
			} else {
				LOGGER.warn("The workflow doesn't contain any task to be executed! id = {}", errorSource.getWorkflow().getId());
			}
		}
		return "OK";
	}
	
	
}
