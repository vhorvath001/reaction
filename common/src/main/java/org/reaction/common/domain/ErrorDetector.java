package org.reaction.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErrorDetector {

	
	private Long id;
	private String name;
	private String messagePattern;
	private ExecutionFlow executionFlow;
	private Systm system;
	private Boolean activated;
	
}
