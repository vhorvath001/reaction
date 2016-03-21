package org.reaction.common.domain.task;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InternalSleepingTask extends SuperTask {

	
	private long ms;
	
	
}
