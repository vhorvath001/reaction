package org.reaction.common.domain;

import java.util.Calendar;

import org.reaction.common.contants.EventStatusEnum;

import lombok.Data;

@Data
public class EventLifeHistory {

	private Calendar date;
	private EventStatusEnum eventStatus;
	
}
