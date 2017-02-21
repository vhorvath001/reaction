package org.reaction.common.domain;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
public class ExecutionFlow {

	
	private Long id;
	private String name;
	private Integer timeBetweenExecutions;
	private Integer multipleEventsCnt;
	private Integer multipleEventsTimeframe;
	private Boolean confirmationNeeded;
	private Integer executionTime;
	
}