package org.reaction.engine.tasks;

import org.reaction.common.domain.Command;
import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.engine.persistence.service.RepositoryCommandsToBeExecutedService;
import org.springframework.beans.factory.annotation.Autowired;

import lombok.Data;


public class ExternalTaskCommand extends SuperCommand implements Command {

	
	private ExternalTask externalTask;
	@Autowired
	private RepositoryCommandsToBeExecutedService repositoryCommandsToBeExecutedService;
	
	
	public ExternalTaskCommand(ExternalTask externalTask) {
		this.externalTask = externalTask;
	}
	
	
	@Override
	public void execute(Long eventLifeId) {
		// storing the external task in the COMMANDS_TO_BE_EXECUTED table
		CommandsToBeExecuted d = CommandsToBeExecuted.builder()
													 .executed(false)
													 .eventLife(eventLife).build();
		repositoryCommandsToBeExecutedService.save(d);
	}


	@Override
	public Long getTaskId() {
		return externalTask.getId();
	}

		
}