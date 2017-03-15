package org.reaction.common.domain;

import java.util.Calendar;

import org.reaction.common.contants.EventStatusEnum;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EventLifeHistory {

	private Calendar date;
	private EventStatusEnum eventStatus;
	
}
