package org.reaction.engine.persistence.service;

import java.util.List;

import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.common.domain.ScheduledTask;

public interface ScheduledTaskService {

	
	public ScheduledTask save(ScheduledTask d);
	public boolean isTaskExecuted(ScheduledTask d);
	public List<ScheduledTask> getTasksNotBeingExecuted();
	
}
