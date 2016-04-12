package org.reaction.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class ErrorSource {

	
	private Long id;
	private String errorName;
	private String message;
	private Workflow workflow;
	private System system;
	
}
