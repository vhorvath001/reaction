package org.reaction.engine.persistence.repository;


import java.util.List;

import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledExecutionFlowEntity;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface ScheduledExecutionFlowEntityRepository extends JpaRepository<ScheduledExecutionFlowEntity, Long> {
	
}
