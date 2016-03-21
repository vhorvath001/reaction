package org.reaction.engine.persistence.repository;

import org.reaction.engine.persistence.model.EventLifeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EventLifeEntityRepository extends JpaRepository<EventLifeEntity, Long> {
	
	@Query("SELECT ele.response " +
			"FROM EventLifeEntity ele " +
			"WHERE ele.order = :order AND " +
			" ele.taskEntity.i")
	public String findResponse();
}
