package org.reaction.engine.persistence.repository;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.EventLifeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventLifeEntityRepository extends JpaRepository<EventLifeEntity, Long> {
	
//	@Query("SELECT ele.result " +
//			"FROM EventLifeEntity ele " +
//			"WHERE ele.order = :order AND " +
//			" ele.taskEntity.id")
//	public String findResult();
	
	public EventLifeEntity findByOrderAndEventEntity(Integer order, EventEntity eventEntity);
	
	public int countByEventEntityAndEventStatus(EventEntity eventEntity, EventStatusEnum eventStatus);
	
}
