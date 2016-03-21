package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskEntityRepository extends JpaRepository<TaskEntity, Long> {

	public List<TaskEntity> findByPrimaryTaskEntity(TaskEntity primaryTaskEntity);
	
	public List<TaskEntity> findBySecondaryTaskEntity(TaskEntity secondaryTaskEntity);
	
	public TaskEntity findTopByWorkflowEntityOrderByOrderAsc(WorkflowEntity workflowEntity);
	
}
