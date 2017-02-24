package org.reaction.engine.persistence.service.impl;

import java.util.List;

import javax.transaction.Transactional;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledExecutionFlow;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.engine.persistence.converter.EventToDomainConverter;
import org.reaction.engine.persistence.converter.EventToEntityConverter;
import org.reaction.engine.persistence.converter.ScheduledExecutionFlowToDomainConverter;
import org.reaction.engine.persistence.converter.ScheduledExecutionFlowToEntityConverter;
import org.reaction.engine.persistence.converter.ExecutionFlowToEntityConverter;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledExecutionFlowEntity;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;
import org.reaction.engine.persistence.repository.EventEntityRepository;
import org.reaction.engine.persistence.repository.ScheduledExecutionFlowEntityRepository;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledExecutionFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryScheduledExecutionFlowService implements ScheduledExecutionFlowService {

	
	@Autowired
	private ScheduledExecutionFlowEntityRepository scheduledExecutionFlowEntityRepository;
	@Autowired
	private ScheduledExecutionFlowToEntityConverter<ScheduledExecutionFlow, ScheduledExecutionFlowEntity> scheduledExecutionFlowToEntityConverter;
	@Autowired
	private ScheduledExecutionFlowToDomainConverter<ScheduledExecutionFlowEntity, ScheduledExecutionFlow> scheduledExecutionFlowToDomainConverter;
	
	
	@Override
	@Transactional
	public ScheduledExecutionFlow save(ScheduledExecutionFlow scheduledExecutionFlow) {
		ScheduledExecutionFlowEntity entity = scheduledExecutionFlowToEntityConverter.convert(scheduledExecutionFlow);
		ScheduledExecutionFlowEntity savedEntity = scheduledExecutionFlowEntityRepository.save(entity);
		return scheduledExecutionFlowToDomainConverter.convert(savedEntity);
	}

}