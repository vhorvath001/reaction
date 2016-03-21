package org.reaction.common.domain;

import java.util.Calendar;

import org.reaction.common.contants.EventStatusEnum;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EventLife {

	
	private long id;
	private Calendar date;
	private Integer order;
	private String response;
	private EventStatusEnum eventStatus;
	private Event event;
	private Command task;

}
