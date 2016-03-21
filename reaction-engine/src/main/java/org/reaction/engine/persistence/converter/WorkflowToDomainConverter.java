package org.reaction.engine.persistence.converter;


import org.reaction.common.domain.Command;
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.springframework.beans.factory.annotation.Autowired;


public class WorkflowToDomainConverter<A, B> implements SuperConverter<WorkflowEntity, Workflow> {


	@Autowired
	private TaskToDomainConverter<TaskEntity, Command> taskToDomainConverter;
	

	@Override
	public Workflow apply(WorkflowEntity workflowEntity) {
		// setting the basic properties
		Workflow workflow = Workflow.builder()
                                    .id(workflowEntity.getId())
                                    .tasks(taskToDomainConverter.convertToList(workflowEntity.getTasks())).build();
		return workflow;
	}
	
}
