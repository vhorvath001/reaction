package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Event;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.springframework.beans.factory.annotation.Autowired;

public class EventToDomainConverter<A, B> implements SuperConverter<EventEntity, Event> {

	
	@Autowired
	private ErrorSourceToDomainConverter<ErrorSourceEntity, ErrorSource> errorSourceToDomainConverter;


	@Override
	public Event apply(EventEntity e) {
		if (e == null) {
			return null;
		}
		Event d = Event.builder()
				 	   .errorSource( errorSourceToDomainConverter.convert(e.getErrorSourceEntity()) )
				 	   .systmId(e.getSystmId())
				 	   .id(e.getId())
				 	   .identifier(e.getIdentifier())
				 	   .logLevel(e.getLogLevel())
				 	   .startDate(e.getStartDate())
				 	   .endDate(e.getEndDate())
				 	   .firstEventArrived(e.getFirstEventArrived())
				 	   .successful(e.getSuccessful())
				 	   .message(e.getMessage()).build();
		return d;
	}


}
