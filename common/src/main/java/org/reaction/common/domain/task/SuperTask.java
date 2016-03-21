package org.reaction.common.domain.task;

import org.reaction.common.domain.Workflow;

import lombok.Data;

@Data
public abstract class SuperTask {

	
	private long id;
	private Integer order;
	private Workflow workflow;
	
}
