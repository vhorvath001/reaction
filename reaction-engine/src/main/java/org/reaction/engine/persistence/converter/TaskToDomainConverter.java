package org.reaction.engine.persistence.converter;

import java.util.List;

import javax.annotation.Resource;

import org.reaction.common.domain.Command;
import org.reaction.common.domain.Workflow;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.common.domain.task.InternalIfElseTask;
import org.reaction.common.domain.task.InternalSleepingTask;
import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.repository.TaskEntityRepository;
import org.reaction.engine.tasks.ExternalTaskCommand;
import org.reaction.engine.tasks.IfElseTaskCommand;
import org.reaction.engine.tasks.SleepingTaskCommand;

public class TaskToDomainConverter<A, B> implements SuperConverter<TaskEntity, Command> {

	
	@Resource
	private TaskEntityRepository taskEntityRepository;

	
	@Override
	public Command apply(TaskEntity t) {
		Command command = null;
   		Workflow workflow = Workflow.builder()
                                    .id(t.getWorkflowEntity().getId()).build();
		switch(t.getInternalTask()) {
			case EXTERNAL:
				ExternalTask externalTask = ExternalTask.builder()
                										.command(t.getCommand())
                										.host(t.getHost()).build();
				externalTask.setId(t.getId());
				externalTask.setOrder(t.getOrder());
				externalTask.setWorkflow(workflow);
				command = new ExternalTaskCommand(externalTask);
			case IF_ELSE:
				List<Command> ifBranchCommands = convertToList(taskEntityRepository.findByPrimaryTaskEntity(t));
                List<Command> elseBranchCommands = convertToList(taskEntityRepository.findBySecondaryTaskEntity(t));
                InternalIfElseTask task = InternalIfElseTask.builder()
                											.ifOperation(t.getIfOperation())
                											.ifValue(t.getIfValue())
                											.ifBranchCommands(ifBranchCommands)
                											.elseBranchCommands(elseBranchCommands).build();
                task.setId(t.getId());
                task.setOrder(t.getOrder());
                task.setWorkflow(workflow);
                command = new IfElseTaskCommand(task);
				break;
			case SLEEPING:
				InternalSleepingTask task2 = InternalSleepingTask.builder()
                                                                 .ms(t.getSleepingTime()).build();
                task2.setId(t.getId());
                task2.setOrder(t.getOrder());
                task2.setWorkflow(workflow);
				command = new SleepingTaskCommand(task2);
		}
		return command;
	}

	

}
