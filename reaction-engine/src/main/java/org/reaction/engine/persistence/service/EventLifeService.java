package org.reaction.engine.persistence.service;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;

public interface EventLifeService {

	public EventLife getEventLife(Long eventLifeId);
	
	public EventLife save(EventLife eventLife);

	public EventLife getEventLifeByOrderAndEvent(Integer order, Event event);

	public int getCountByEventAndEventStatus(Event latestEvent, EventStatusEnum eventStatus);
	
}
