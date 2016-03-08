package org.reaction.common.domain;

import java.util.Calendar;

import org.reaction.common.contants.LogLevelEnum;

import lombok.Data;

@Data
public class Event {

	
	private LogLevelEnum logLevel;
	private Calendar date;
	private String message;
	private String host;
	
}
