package org.reaction.engine.persistence.service;

import org.reaction.common.domain.EventLife;

public interface EventLifeService {

	public EventLife getEventLife(Long eventLifeId);
	
	public EventLife save(EventLife eventLife);
	
}
