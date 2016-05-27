package org.reaction.common.domain;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Workflow {

	
	private Long id;
	private String name;
	private Integer timeBetweenExecutions;
	private Integer multipleEventsCnt;
	private Integer multipleEventsTimeframe;
	
}