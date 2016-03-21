package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.EventLifeEntity;
import org.reaction.engine.persistence.model.TaskEntity;
import org.springframework.beans.factory.annotation.Autowired;

public class EventLifeToEntityConverter<A, B> implements SuperConverter<EventLife, EventLifeEntity> {

	
	@Override
	public EventLifeEntity apply(EventLife d) {
		TaskEntity taskEntity = TaskEntity.builder()
										  .id(d.getId()).build();
		EventEntity eventEntity = EventEntity.builder()
											 .id(d.getId()).build();
		EventLifeEntity e = EventLifeEntity.builder()
									 .date(d.getDate())
									 .eventEntity(eventEntity)
									 .eventStatus(d.getEventStatus())
									 .id(d.getId())
									 .order(d.getOrder())
									 .response(d.getResponse())
									 .taskEntity(taskEntity).build();
		return e;
	}
	

}
