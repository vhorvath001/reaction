package org.reaction.engine.persistence.converter;

import java.util.List;

import org.reaction.common.domain.SuperCommand;
import org.reaction.common.domain.Workflow;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.common.domain.task.InternalIfElseTask;
import org.reaction.common.domain.task.InternalSleepingTask;
import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.service.TaskService;
import org.reaction.engine.tasks.ExternalTaskCommand;
import org.reaction.engine.tasks.IfElseTaskCommand;
import org.reaction.engine.tasks.SleepingTaskCommand;
import org.reaction.engine.tasks.SuperNextCommand;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

public class TaskToDomainConverter<A, B> implements SuperConverter<TaskEntity, SuperCommand> {

	
	@Autowired
	private TaskService taskService;
	@Autowired
	private ApplicationContext context;	

	
	@Override
	public SuperCommand apply(TaskEntity t) {
		if (t == null) {
			return null;
		}
		SuperNextCommand command = null;
		Workflow workflow = null;
		if (t.getWorkflowEntity() != null) {
			workflow = Workflow.builder()
                               .id(t.getWorkflowEntity().getId()).build();
		}
		switch(t.getInternalTask()) {
			case EXTERNAL:
				ExternalTask externalTask = ExternalTask.builder()
                										.command(t.getCommand())
                										.host(t.getHost()).build();
				externalTask.setId(t.getId());
				externalTask.setOrder(t.getOrder());
				externalTask.setWorkflow(workflow);
				externalTask.setPrimaryTaskId(t.getPrimaryTaskEntity() == null ? null : t.getPrimaryTaskEntity().getId());
                externalTask.setSecondaryTaskId(t.getSecondaryTaskEntity() == null ? null : t.getSecondaryTaskEntity().getId());
				externalTask.setCommand(t.getCommand());
				externalTask.setHost(t.getHost());
				command = (ExternalTaskCommand) context.getBean("externalTaskCommand", externalTask);
				break;
			case IF_ELSE:
				List<SuperCommand> ifBranchCommands = taskService.getByPrimaryTaskOrderBy(t.getId());
                List<SuperCommand> elseBranchCommands = taskService.getBySecondaryTaskOrderBy(t.getId());
                InternalIfElseTask internalIfElseTask = InternalIfElseTask.builder()
                					               						  .ifOperation(t.getIfOperation())
                					               						  .ifValue(t.getIfValue())
                					               						  .firstCommandInIf(ifBranchCommands == null || ifBranchCommands.size() == 0 ? null : ifBranchCommands.get(0))
                					               						  .firstCommandInElse(elseBranchCommands == null || elseBranchCommands.size() == 0 ? null : elseBranchCommands.get(0)).build();
                internalIfElseTask.setId(t.getId());
                internalIfElseTask.setOrder(t.getOrder());
                internalIfElseTask.setWorkflow(workflow);
                internalIfElseTask.setPrimaryTaskId(t.getPrimaryTaskEntity() == null ? null : t.getPrimaryTaskEntity().getId());
                internalIfElseTask.setSecondaryTaskId(t.getSecondaryTaskEntity() == null ? null : t.getSecondaryTaskEntity().getId());
                internalIfElseTask.setIfValue(t.getIfValue());
                internalIfElseTask.setIfOperation(t.getIfOperation());
				command = (IfElseTaskCommand) context.getBean("ifElseTaskCommand", internalIfElseTask);
				break;
			case SLEEPING:
				InternalSleepingTask internalSleepingTask = InternalSleepingTask.builder()
                                                                                .ms(t.getSleepingTime()).build();
                internalSleepingTask.setId(t.getId());
                internalSleepingTask.setOrder(t.getOrder());
                internalSleepingTask.setWorkflow(workflow);
                internalSleepingTask.setPrimaryTaskId(t.getPrimaryTaskEntity() == null ? null : t.getPrimaryTaskEntity().getId());
                internalSleepingTask.setSecondaryTaskId(t.getSecondaryTaskEntity() == null ? null : t.getSecondaryTaskEntity().getId());
                internalSleepingTask.setMs(t.getSleepingTime());
				command = (SleepingTaskCommand) context.getBean("sleepingTaskCommand", internalSleepingTask);
				break;
		}
		return command;
	}

	

}
