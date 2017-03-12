package org.reaction.common.domain.task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@EqualsAndHashCode(callSuper=true)
@NoArgsConstructor
@AllArgsConstructor
public class ExternalTask extends SuperTask {

	
	private String command;
	private String osUser;
	private String host;
	private String outputPattern;
	
}