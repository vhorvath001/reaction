package org.reaction.common.domain;

import java.util.Calendar;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkerStatus {

	private Long id;
	private String host;
	private Calendar refreshSystems;
	private Calendar reportEvent;
	private Calendar checkCommands;
	private Calendar sendCommandResult;
	
}
