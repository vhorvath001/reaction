package org.reaction.engine.persistence.service;

import java.util.List;

import org.reaction.common.domain.SuperCommand;

public interface TaskService {

	public List<SuperCommand> getNextTask(Long primaryTaskId, Long secondaryTaskId, Long workflowId, Integer order);
	
	public SuperCommand getCommandById(Long taskId);
	
	public List<SuperCommand> getByPrimaryTaskOrderBy(Long taskId);
	
	public List<SuperCommand> getBySecondaryTaskOrderBy(Long taskId);
	
}
