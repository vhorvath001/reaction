package org.reaction.engine.persistence.service;

import java.util.List;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ExecutionFlow;

public interface EventService {

	public Event save(Event event);
	
	public Event getLatestFinishedEventByExecutionFlow(ExecutionFlow executionFlow);
	
	public Event getLatestEventByExecutionFlow(ExecutionFlow executionFlow);
	
	public Event getEvent(Long id);
	
	public boolean isScheduledEventExecuted(Event e);
	
	public List<Event> getScheduledEventsNotBeingExecuted();
	
}
