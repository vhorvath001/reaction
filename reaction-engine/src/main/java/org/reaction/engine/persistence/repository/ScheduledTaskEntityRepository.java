package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.CommandsToBeExecutedEntity;
import org.reaction.engine.persistence.model.ScheduledTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ScheduledTaskEntityRepository extends JpaRepository<ScheduledTaskEntity, Long> {

	@Query(value = "SELECT st.* " +
	               "FROM scheduled_task st " +
	               "WHERE st.id = :id AND " +
	               "st.is_started = 'false' " +
	               "FOR UPDATE",
	   nativeQuery = true)
	public List<ScheduledTaskEntity> getTaskNotBeingExecuted(@Param("id") Long id);
	
	
	@Query(value = "SELECT st.* " +
                   "FROM scheduled_task st " +
                   "WHERE st.is_started = 'false' " +
                   "FOR UPDATE",
        nativeQuery = true)
	public List<ScheduledTaskEntity> getTasksNotBeingExecuted();
}
