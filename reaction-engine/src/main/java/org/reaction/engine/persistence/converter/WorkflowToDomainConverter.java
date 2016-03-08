package org.reaction.engine.persistence.converter;

import javax.annotation.Resource;

import org.reaction.common.domain.Command;
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.reaction.engine.persistence.repository.TaskEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;

public class WorkflowToDomainConverter /*implements SuperConverter<WorkflowEntity, Workflow>*/ {


	@Resource
	private TaskEntityRepository taskEntityRepository;
	@Autowired
	private SuperConverter<TaskEntity, Command> taskToDomainConverter;
	

	public Workflow convertToDomain(WorkflowEntity workflowEntity) {
		// setting the basic properties
		Workflow workflow = Workflow.builder()
                                    .errorName(workflowEntity.getErrorName())
                                    .system(workflowEntity.getSystem())
                                    .tasks(taskToDomainConverter.convertToDomainList(workflowEntity.getTasks())).build();
		return workflow;
	}
	
}
