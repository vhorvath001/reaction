package org.reaction.common.domain;

import java.util.Calendar;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
public class ScheduledEvent {

	
	private Long id;
	private Calendar scheduledStartDate;
	private Boolean isStarted;
	private Event event;

}
