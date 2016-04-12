package org.reaction.common.domain;


import org.reaction.common.contants.LogLevelEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {

	
	private Long id;
	private String identifier;
	private LogLevelEnum logLevel;
	private String message;
	private String host;
	private ErrorSource errorSource;

}
