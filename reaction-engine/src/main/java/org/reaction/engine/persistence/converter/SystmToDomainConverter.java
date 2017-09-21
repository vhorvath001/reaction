package org.reaction.engine.persistence.converter;


import java.time.Clock;

import org.reaction.common.domain.MaintenanceWindow;
import org.reaction.common.domain.Systm;
import org.reaction.engine.persistence.model.SystmEntity;


public class SystmToDomainConverter<A, B> implements SuperConverter<SystmEntity, Systm> {


	@Override
	public Systm apply(SystmEntity e) {
		if (e == null) {
			return null;
		}
		// setting the basic properties
		Systm system = Systm.builder()
                              .id(e.getId())
                              .description(e.getDescription())
                              .host(e.getHost())
                              .logPath(e.getLogPath())
                              .name(e.getName())
                              .parent(convert(e.getParent()))
                              .logLevel(e.getLogLevel())
                              .logHeaderPattern(e.getLogHeaderPattern())
                              .logHeaderPatternEnabled(e.getLogHeaderPatternEnabled())
                              .maintenanceWindow(new MaintenanceWindow(e.getMaintenanceWindow(), Clock.systemDefaultZone()))
                              .type(e.getType()).build();
		return system;
	}
	
}
