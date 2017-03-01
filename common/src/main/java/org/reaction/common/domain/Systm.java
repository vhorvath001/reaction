package org.reaction.common.domain;

import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.contants.SystemTypeEnum;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties({ "maintenanceWindow" })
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