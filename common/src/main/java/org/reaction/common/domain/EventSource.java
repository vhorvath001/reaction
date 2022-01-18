package org.reaction.common.domain;

import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.contants.EventSourceHierarchyTypeEnum;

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
public class EventSource {


	protected Long id;
	protected String name;
	protected String host;
	protected String logPath;
	protected String logHeaderPattern;
	protected Boolean logHeaderPatternEnabled;
	private String description;
	protected EventSourceHierarchyTypeEnum type;
	protected LogLevelEnum logLevel;
	private MaintenanceWindow maintenanceWindow;
	private EventSource parent;
	private EventSourceType eventSourceType;
	private String identifiers;
	
}