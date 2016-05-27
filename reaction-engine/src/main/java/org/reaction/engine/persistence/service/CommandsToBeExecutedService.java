package org.reaction.engine.persistence.service;

import java.util.List;

import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.engine.persistence.model.CommandsToBeExecutedEntity;

public interface CommandsToBeExecutedService {

	
	public void save(CommandsToBeExecuted d);
	
	public List<CommandsToBeExecuted> processCommandsToBeExecuted(String host);
	
}
