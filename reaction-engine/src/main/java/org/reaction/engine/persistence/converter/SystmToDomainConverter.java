package org.reaction.engine.persistence.converter;


import java.time.Clock;

import org.reaction.common.domain.InputSourceType;
import org.reaction.common.domain.MaintenanceWindow;
import org.reaction.common.domain.Systm;
import org.reaction.engine.persistence.model.InputSourceTypeEntity;
import org.reaction.engine.persistence.model.SystmEntity;
import org.springframework.beans.factory.annotation.Autowired;


public class SystmToDomainConverter<A, B> implements SuperConverter<SystmEntity, Systm> {

	@Autowired
	private InputSourceTypeToDomainConverter<InputSourceTypeEntity, InputSourceType> inputSourceTypeToDomainConverter;

	@Override
	public Systm apply(SystmEntity e) {
		if (e == null) {
			return null;
		}
		// setting the basic properties
		return Systm.builder()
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
                              .type(e.getType())
                              .inputSourceType( inputSourceTypeToDomainConverter.convert(e.getInputSourceTypeEntity()) )
                              .identifiers(e.getIdentifiers()).build();
	}
	
}
