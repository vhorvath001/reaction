package org.reaction.common.domain.task;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Builder
@EqualsAndHashCode(callSuper=true)
public class ExternalTask extends SuperTask {

	
	private String command;
	private String host;
	private String outputPattern;
	
}