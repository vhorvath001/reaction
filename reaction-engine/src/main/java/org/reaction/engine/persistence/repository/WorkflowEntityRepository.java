package org.reaction.engine.persistence.repository;

import org.reaction.engine.persistence.model.WorkflowEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowEntityRepository extends JpaRepository<WorkflowEntity, Long> {

	public WorkflowEntity findByErrorNameAndSystem(String errorName, String system);
	
}
