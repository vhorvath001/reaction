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


	protected Long id;
	protected String name;
	protected String host;
	protected String logPath;
	protected String logHeaderPattern;
	protected Boolean logHeaderPatternEnabled;
	private String description;
	protected SystemTypeEnum type;
	protected LogLevelEnum logLevel;
	private MaintenanceWindow maintenanceWindow;
	private Systm parent;
	private InputSourceType inputSourceType;
	private String identifiers;
	
}