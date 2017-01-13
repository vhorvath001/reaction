package org.reaction.common.domain;

import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.contants.SystemTypeEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Systm {


	private Long id;
	private String name;
	private String host;
	private String logPath;
	private String logHeaderPattern;
	private String description;
	private SystemTypeEnum type;
	private LogLevelEnum logLevel;
	private MaintenanceWindow maintenanceWindow;
	private Systm parent;
	
}