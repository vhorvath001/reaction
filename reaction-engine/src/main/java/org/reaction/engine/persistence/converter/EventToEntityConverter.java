package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.Event;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.model.EventEntity;

public class EventToEntityConverter<A, B> implements SuperConverter<Event, EventEntity> {

	
	@Override
	public EventEntity apply(Event d) {
		if (d == null) {
			return null;
		}
		ErrorSourceEntity errorSourceEntity = ErrorSourceEntity.builder()
															   .id(d.getErrorSource().getId()).build();
		
		EventEntity e = EventEntity.builder()
								   .errorSourceEntity(errorSourceEntity)
								   .host(d.getHost())
								   .id(d.getId())
								   .identifier(d.getIdentifier())
								   .logLevel(d.getLogLevel())
								   .message(d.getMessage()).build();
		return e;
	}


}
