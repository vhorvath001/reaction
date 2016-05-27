package org.reaction.engine.persistence.service;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.Workflow;

public interface EventService {

	public Event save(Event event);
	
	public Event getLatestFinishedEventByWorkflow(Workflow workflow);
	
	public Event getLatestEventByWorkflow(Workflow workflow);
	
}
