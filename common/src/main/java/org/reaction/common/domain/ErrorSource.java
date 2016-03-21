package org.reaction.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class ErrorSource {

	
	private long id;
	private String errorName;
	private String system;
	private String host;
	private String message;
	private Workflow workflow;
	
}
