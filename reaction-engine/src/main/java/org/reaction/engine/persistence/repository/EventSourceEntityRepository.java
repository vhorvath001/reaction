package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.EventSourceTypeEntity;
import org.reaction.engine.persistence.model.EventSourceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventSourceEntityRepository extends JpaRepository<EventSourceEntity, Long> {
	
	public List<EventSourceEntity> findByHost(String host);
	
	public List<EventSourceEntity> findByParent(EventSourceEntity parent);

	public List<EventSourceEntity> findByEventSourceTypeEntity(EventSourceTypeEntity eventSourceTypeEntity);
	
}
