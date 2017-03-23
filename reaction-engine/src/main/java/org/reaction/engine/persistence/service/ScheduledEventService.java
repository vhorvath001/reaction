package org.reaction.engine.persistence.service;

import java.util.List;

import org.reaction.common.domain.ScheduledEvent;

public interface ScheduledEventService {

	
	public ScheduledEvent save(ScheduledEvent d);
	
	public boolean isTaskExecuted(ScheduledEvent d);
	
	public List<ScheduledEvent> getTasksNotBeingExecuted();
	
	public void delete(ScheduledEvent d);
	
	public ScheduledEvent getScheduledEvent(Long id);
}
