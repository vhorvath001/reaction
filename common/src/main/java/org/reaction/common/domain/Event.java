package org.reaction.common.domain;


import java.util.Calendar;

import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.contants.LogLevelEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {

	
	private Long id;
	private String identifier;
	private LogLevelEnum logLevel;
	private EventInitiatorEnum initiatedBy;
	private EventStatusEnum status;
	private String message;
	private Long systmId;
	private Calendar startDate;
	private Calendar endDate;
	private Calendar firstEventArrived;
	private Integer multipleEventsCounter;
	private Boolean successful;
	private Boolean started;
	private String reason;
	private ExecutionFlow executionFlow;
	private ErrorDetector errorDetector;
	private ScheduledExecutionFlow scheduledExecutionFlow;

}
