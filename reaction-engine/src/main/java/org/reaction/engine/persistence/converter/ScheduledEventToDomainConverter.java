package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledEventEntity;
import org.springframework.beans.factory.annotation.Autowired;

public class ScheduledEventToDomainConverter<A, B> implements SuperConverter<ScheduledEventEntity, ScheduledEvent> {

	
	@Autowired
	private EventToDomainConverter<EventEntity, Event> eventToDomainConverter;
	
	
	@Override
	public ScheduledEvent apply(ScheduledEventEntity e) {
		if (e == null) {
			return null;
		}
		ScheduledEvent d = ScheduledEvent.builder()
									   .id(e.getId())
									   .scheduledStartDate(e.getScheduledStartDate())
									   .isStarted(e.getIsStarted())
									   .event( eventToDomainConverter.convert(e.getEventEntity()) ).build();
		return d;
	}
	

}
