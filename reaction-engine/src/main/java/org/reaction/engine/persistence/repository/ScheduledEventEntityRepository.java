package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.ScheduledEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ScheduledEventEntityRepository extends JpaRepository<ScheduledEventEntity, Long> {

	@Query(value = "SELECT se.* " +
	               "FROM scheduled_event se " +
	               "WHERE se.id = :id AND " +
	               "se.is_started = 'false' " +
	               "FOR UPDATE",
	   nativeQuery = true)
	public List<ScheduledEventEntity> getTaskNotBeingExecuted(@Param("id") Long id);
	
	
	@Query(value = "SELECT se.* " +
                   "FROM scheduled_event se " +
                   "WHERE se.is_started = 'false' " +
                   "FOR UPDATE",
        nativeQuery = true)
	public List<ScheduledEventEntity> getTasksNotBeingExecuted();
}
