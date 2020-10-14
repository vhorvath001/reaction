package org.reaction.common.dto;

import java.util.List;
import java.util.Map;

import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.contants.SystemTypeEnum;
import org.reaction.common.domain.InputSourceType;
import org.reaction.common.domain.MaintenanceWindow;
import org.reaction.common.domain.Systm;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(callSuper = true)
public class SystmWithErrorDetectorPattern extends Systm {
	

	private List<Map<Long,String>> pattern;
	
	public SystmWithErrorDetectorPattern(Long id, String name, String host, String logPath, String logHeaderPattern, Boolean logHeaderPatternEnabled,
			String description, SystemTypeEnum type, LogLevelEnum logLevel, MaintenanceWindow maintenanceWindow, Systm parent, List<Map<Long, String>> pattern,
			InputSourceType inputSourceType, String identifiers) {
		super(id, name, host, logPath, logHeaderPattern, logHeaderPatternEnabled, description, type, logLevel, maintenanceWindow, parent, inputSourceType, identifiers);
		this.pattern = pattern;
	}	
	
}