package org.reaction.engine.persistence.service;

import java.util.List;

import org.reaction.common.contants.NotificationSourceEnum;
import org.reaction.common.domain.Systm;
import org.reaction.engine.persistence.model.SystmEntity;

public interface SystmService {

	public List<Systm> getSystmByHost(String host);
	
	public SystmEntity getSystmEntity(Long systmId);
	
	public Systm getSystm(Long systmId);

	public Systm getSystmAndFillProperties(Long systmId);
	
	public Systm getSystmByThirdPartyMonitoringIdAndNotificationSource(String thirdPartyMonitoringId, NotificationSourceEnum notificationSource);
}
