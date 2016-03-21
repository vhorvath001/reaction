package org.reaction.common.domain;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Workflow {

	
	private long id;
	private List<Command> tasks;
	
}