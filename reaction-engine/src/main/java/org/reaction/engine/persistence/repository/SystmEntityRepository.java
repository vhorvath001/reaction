package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.common.contants.NotificationSourceEnum;
import org.reaction.engine.persistence.model.SystmEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystmEntityRepository extends JpaRepository<SystmEntity, Long> {
	
	public List<SystmEntity> findByHost(String host);
	
	public List<SystmEntity> findByParent(SystmEntity parent);

	public SystmEntity findByName(String name);
	
	public SystmEntity findByThirdPartyMonitoringIdAndNotificationSource(String thirdPartyMonitoringId, NotificationSourceEnum notificationSource);
	
}
