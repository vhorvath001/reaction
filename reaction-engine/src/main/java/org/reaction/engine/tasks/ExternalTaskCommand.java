package org.reaction.engine.tasks;

import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.engine.persistence.service.CommandsToBeExecutedService;
import org.springframework.beans.factory.annotation.Autowired;


public class ExternalTaskCommand extends SuperNextCommand {

	
	private ExternalTask externalTask;
	@Autowired
	private CommandsToBeExecutedService repositoryCommandsToBeExecutedService;
	
	
	public ExternalTaskCommand(ExternalTask externalTask) {
		this.externalTask = externalTask;
	}
	
	
	@Override
	// the external commands are executed asynchronously => only save the CommandsToBeExecuted to DB here and the worker will poll the WorkerController.checkCommand(...)
	protected void _execute(EventLife eventLife) {
		// storing the external task in the COMMANDS_TO_BE_EXECUTED table -> the record will be read in WorkerController.checkCommand(...)
		CommandsToBeExecuted d = CommandsToBeExecuted.builder()
													 .executed(false)
													 .eventLife(eventLife).build();
		repositoryCommandsToBeExecutedService.save(d);
	}


	@Override
	public SuperTask getSuperTask() {
		return externalTask;
	}

		
}