package org.reaction.engine.persistence.converter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.domain.SuperCommand;
import org.reaction.common.domain.task.EmailSendingTask;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.common.domain.task.FailureTask;
import org.reaction.common.domain.task.InternalIfElseTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.service.TaskService;
import org.reaction.engine.tasks.EmailSendingTaskCommand;
import org.reaction.engine.tasks.ExternalTaskCommand;
import org.reaction.engine.tasks.FailureTaskCommand;
import org.reaction.engine.tasks.IfElseTaskCommand;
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
		ExecutionFlow executionFlow = null;
		if (t.getExecutionFlowEntity() != null) {
			executionFlow = ExecutionFlow.builder().id(t.getExecutionFlowEntity().getId()).build();
		}
		switch(t.getInternalTask()) {
			case EXTERNAL:
				ExternalTask externalTask = ExternalTask.builder()
                										.command(t.getCommand())
                										.osUser(t.getOsUser())
                										.host(t.getHost())
                										.outputPattern(t.getOutputPattern()).build();
				setBasicProperties(externalTask, t, executionFlow);
				command = (ExternalTaskCommand) context.getBean("externalTaskCommand", externalTask);
				break;
			case IF_ELSE:
				List<SuperCommand> ifBranchCommands = taskService.getByPrimaryTaskOrderBy(t.getId());
                List<SuperCommand> elseBranchCommands = taskService.getBySecondaryTaskOrderBy(t.getId());
                InternalIfElseTask internalIfElseTask = InternalIfElseTask.builder()
                					               						  .ifOperation(t.getIfOperation())
                					               						  .ifValue(t.getIfValue())
                					               						  .ifValueNumber(t.getIfValueNumber())
                					               						  .firstCommandInIf(ifBranchCommands == null || ifBranchCommands.size() == 0 ? null : ifBranchCommands.get(0))
                					               						  .firstCommandInElse(elseBranchCommands == null || elseBranchCommands.size() == 0 ? null : elseBranchCommands.get(0)).build();
                setBasicProperties(internalIfElseTask, t, executionFlow);
				command = (IfElseTaskCommand) context.getBean("ifElseTaskCommand", internalIfElseTask);
				break;
			case EMAIL_SENDING:
				List<String> recipients = t.getMailRecipients() == null ? new ArrayList<>() :
				                          Arrays.asList(t.getMailRecipients().split(",")).stream()
																						 .map(r -> r.trim())
																						 .collect(Collectors.toList());
				EmailSendingTask emailSendingTask = EmailSendingTask.builder()
																	.recipients(recipients)
																	.subject(t.getMailSubject())
																	.content(t.getMailContent()).build();
                setBasicProperties(emailSendingTask, t, executionFlow);
				command = (EmailSendingTaskCommand) context.getBean("emailSendingTaskCommand", emailSendingTask);
				break;
			case FAILURE:
				FailureTask failureTask = FailureTask.builder().build();
				setBasicProperties(failureTask, t, executionFlow);
				command = (FailureTaskCommand) context.getBean("failureTaskCommand", failureTask);
				break;
				
		}
		return command;
	}


	private void setBasicProperties(SuperTask superTask, TaskEntity t, ExecutionFlow executionFlow) {
		superTask.setId(t.getId());
		superTask.setName(t.getName());
		superTask.setOrder(t.getOrder());
		superTask.setExecutionFlow(executionFlow);
		superTask.setPrimaryTaskId(t.getPrimaryTaskEntity() == null ? null : t.getPrimaryTaskEntity().getId());
		superTask.setSecondaryTaskId(t.getSecondaryTaskEntity() == null ? null : t.getSecondaryTaskEntity().getId());
	}


}