package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledEventEntity;
import org.springframework.beans.factory.annotation.Autowired;

public class ScheduledEventToEntityConverter<A, B> implements SuperConverter<ScheduledEvent, ScheduledEventEntity> {

	
	@Autowired
	private EventToEntityConverter<Event, EventEntity> eventToEntityConverter;
	
	
	@Override
	public ScheduledEventEntity apply(ScheduledEvent d) {
		if (d == null) {
			return null;
		}
		ScheduledEventEntity e = ScheduledEventEntity.builder()
											       .id(d.getId())
											       .scheduledStartDate(d.getScheduledStartDate())
											       .isStarted(d.getIsStarted())
											       .eventEntity( eventToEntityConverter.convert(d.getEvent()) ).build();
		return e;
	}
	

}
