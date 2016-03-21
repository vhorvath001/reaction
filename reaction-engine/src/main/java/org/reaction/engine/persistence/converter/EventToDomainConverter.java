package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.Command;
import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.EventLifeEntity;
import org.reaction.engine.persistence.model.TaskEntity;
import org.springframework.beans.factory.annotation.Autowired;

public class EventToDomainConverter<A, B> implements SuperConverter<EventEntity, Event> {

	
	@Autowired
	private ErrorSourceToDomainConverter<ErrorSourceEntity, ErrorSource> errorSourceToDomainConverter;


	@Override
	public Event apply(EventEntity e) {
		Event d = Event.builder()
				 	   .errorSource( errorSourceToDomainConverter.convert(e.getErrorSourceEntity()) )
				 	   .host(e.getHost())
				 	   .id(e.getId())
				 	   .identifier(e.getIdentifier())
				 	   .logLevel(e.getLogLevel())
				 	   .message(e.getMessage()).build();
		return d;
	}


}
