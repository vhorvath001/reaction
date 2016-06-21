package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ScheduledTask;
import org.reaction.engine.persistence.model.CommandsToBeExecutedEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.EventLifeEntity;
import org.reaction.engine.persistence.model.ScheduledTaskEntity;
import org.springframework.beans.factory.annotation.Autowired;

public class ScheduledTaskToEntityConverter<A, B> implements SuperConverter<ScheduledTask, ScheduledTaskEntity> {

	
	@Autowired
	private EventToEntityConverter<Event, EventEntity> eventToEntityConverter;
	
	
	@Override
	public ScheduledTaskEntity apply(ScheduledTask d) {
		if (d == null) {
			return null;
		}
		ScheduledTaskEntity e = ScheduledTaskEntity.builder()
											       .id(d.getId())
											       .scheduledStartDate(d.getScheduledStartDate())
											       .isStarted(d.getIsStarted())
											       .eventEntity( eventToEntityConverter.convert(d.getEvent()) ).build();
		return e;
	}
	

}
