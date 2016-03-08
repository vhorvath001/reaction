package org.reaction.common.domain;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExternalTask {

	
	private String command;
	private String host;
	
}
