package org.reaction.common.domain;

import java.util.Calendar;

import org.reaction.common.contants.EventStatusEnum;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EventLife {

	
	private Long id;
	private Calendar date;
	private Integer order;
	private String result;
	private Boolean extCommandSuccesful;
	private EventStatusEnum eventStatus;
	private String errorMessage;
	private Event event;
	private SuperCommand task;

}