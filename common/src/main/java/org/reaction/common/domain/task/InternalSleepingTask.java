package org.reaction.common.domain.task;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Builder
@EqualsAndHashCode(callSuper=true)
public class InternalSleepingTask extends SuperTask {

	
	private Long ms;
	
	
}
