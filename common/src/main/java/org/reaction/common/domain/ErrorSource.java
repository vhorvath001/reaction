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
	private String messagePattern;
	private Workflow workflow;
	private Systm system;
	private Boolean activated;
	
}
