package org.reaction.engine.persistence.repository;

import org.reaction.engine.persistence.model.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventEntityRepository extends JpaRepository<EventEntity, Long> {
	
}
