package org.reaction.common.domain;


import java.util.Calendar;

import org.reaction.common.contants.EventTypeEnum;
import org.reaction.common.contants.LogLevelEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledEvent {

	
	private Long id;
	private String reason;
	private String cronExpression;
	private ExecutionFlow executionFlow;

}
