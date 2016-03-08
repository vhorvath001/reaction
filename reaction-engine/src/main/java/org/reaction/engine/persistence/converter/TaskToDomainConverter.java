package org.reaction.engine.persistence.converter;

import java.util.List;

import javax.annotation.Resource;

import org.reaction.common.domain.Command;
import org.reaction.common.domain.ExternalTask;
import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.repository.TaskEntityRepository;
import org.reaction.engine.tasks.ExternalTaskCommand;
import org.reaction.engine.tasks.IfElseTaskCommand;
import org.reaction.engine.tasks.SleepingTaskCommand;

public class TaskToDomainConverter implements SuperConverter<TaskEntity, Command> {

	
	@Resource
	private TaskEntityRepository taskEntityRepository;

	
	@Override
	public Command apply(TaskEntity t) {
		Command command = null;
		switch(t.getInternalTask()) {
			case EXTERNAL:
				ExternalTask externalTask = ExternalTask.builder()
                										.command(t.getCommand())
                										.host(t.getHost()).build();
				command = new ExternalTaskCommand(externalTask);
			case IF_ELSE:
				List<Command> ifBranchCommands = convertToDomainList(taskEntityRepository.findByPrimaryTaskEntity(t));
                List<Command> elseBranchCommands = convertToDomainList(taskEntityRepository.findBySecondaryTaskEntity(t));
				command = IfElseTaskCommand.builder()
						                   .ifOperation(t.getIfOperation())
						                   .ifValue(t.getIfValue())
						                   .ifBranchCommands(ifBranchCommands)
						                   .elseBranchCommands(elseBranchCommands).build();
				break;
			case SLEEPING:
				command = SleepingTaskCommand.builder()
                                             .ms(t.getSleepingTime()).build();
		}
		return command;
	}

	

}
