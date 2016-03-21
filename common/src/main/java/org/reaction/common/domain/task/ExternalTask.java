package org.reaction.common.domain.task;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExternalTask extends SuperTask {

	
	private String command;
	private String host;
	
}
