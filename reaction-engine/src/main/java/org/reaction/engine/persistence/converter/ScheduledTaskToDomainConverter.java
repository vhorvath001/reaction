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

public class ScheduledTaskToDomainConverter<A, B> implements SuperConverter<ScheduledTaskEntity, ScheduledTask> {

	
	@Autowired
	private EventToDomainConverter<EventEntity, Event> eventToDomainConverter;
	
	
	@Override
	public ScheduledTask apply(ScheduledTaskEntity e) {
		if (e == null) {
			return null;
		}
		ScheduledTask d = ScheduledTask.builder()
									   .id(e.getId())
									   .scheduledStartDate(e.getScheduledStartDate())
									   .isStarted(e.getIsStarted())
									   .event( eventToDomainConverter.convert(e.getEventEntity()) ).build();
		return d;
	}
	

}
