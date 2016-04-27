package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.CommandsToBeExecutedEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommandsToBeExecutedEntityRepository extends JpaRepository<CommandsToBeExecutedEntity, Long> {

//	@Query("SELECT e " +
//	       "FROM CommandsToBeExecutedEntity e " +
//		   "WHERE e.eventLifeEntity.taskEntity.host = :host AND " +
//	       "e.executed is false")
	@Query(value = "SELECT c.* " +
		           "FROM commands_to_be_executed c, event_life el, task t " +
		           "WHERE c.event_life_id = el.id AND " +
		           "el.task_id = t.id AND " +
		           "t.host = :host AND " +
		           "c.is_executed = false " +
		           "FOR UPDATE",
		   nativeQuery = true)
	public List<CommandsToBeExecutedEntity> getCommandsToBeExecutedEntityByHost(@Param("host") String host);
	
}
