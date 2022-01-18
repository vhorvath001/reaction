package org.reaction.engine.persistence.service;

import java.util.List;

import org.reaction.common.domain.EventSourceType;
import org.reaction.common.domain.EventSource;
import org.reaction.engine.persistence.model.EventSourceEntity;

public interface EventSourceService {

	public List<EventSource> getEventSourceByHost(String host);
	
	public EventSourceEntity getEventSourceEntity(Long eventSourceId);
	
	public EventSource getEventSource(Long eventSourceId);

	public EventSource getEventSourceAndFillProperties(Long eventSourceId);

	List<EventSource> getEventSourceByEventSourceType(EventSourceType eventSourceType);
	
}