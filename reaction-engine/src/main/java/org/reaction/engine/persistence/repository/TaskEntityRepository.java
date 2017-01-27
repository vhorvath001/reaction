package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskEntityRepository extends JpaRepository<TaskEntity, Long> {

	public List<TaskEntity> findByPrimaryTaskEntityOrderByOrderAsc(TaskEntity primaryTaskEntity);
	
	public List<TaskEntity> findBySecondaryTaskEntityOrderByOrderAsc(TaskEntity secondaryTaskEntity);
	
	public TaskEntity findTopByWorkflowEntityOrderByOrderAsc(WorkflowEntity workflowEntity);
	
	@Query( "SELECT te " +
			"FROM TaskEntity te " +
			"WHERE te.order > :order AND " +
			"((:primaryTaskId IS NOT NULL AND te.primaryTaskEntity IS NOT NULL AND :primaryTaskId = te.primaryTaskEntity.id) OR " +
			"(:secondaryTaskId IS NOT NULL AND te.secondaryTaskEntity IS NOT NULL AND :secondaryTaskId = te.secondaryTaskEntity.id) OR " +
			"(:workflowId IS NOT NULL AND te.workflowEntity IS NOT NULL AND :workflowId = te.workflowEntity.id)) " +
			"ORDER BY te.order ASC")
	public List<TaskEntity> findNextTask(@Param("primaryTaskId") Long primaryTaskId, 
										 @Param("secondaryTaskId") Long secondaryTaskId, 
										 @Param("workflowId") Long workflowId, 
										 @Param("order") Integer order);
	
}
