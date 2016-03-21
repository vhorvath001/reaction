package org.reaction.common.domain;


import org.reaction.common.contants.LogLevelEnum;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Event {

	
	private long id;
	private String identifier;
	private LogLevelEnum logLevel;
	private String message;
	private String host;
	private ErrorSource errorSource;

}
