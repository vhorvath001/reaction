package org.reaction.common.domain;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.exception.ReactionRuntimeException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EventLife {

	private Long id;
	private Calendar date;
	private Integer order;
	private String output;
	private String extractedValue;
	private Boolean extCommandSuccesful;
	private EventStatusEnum eventStatus;
	private String history;
	private String errorMessage;
	private Event event;
	private SuperCommand task;

	public List<EventLifeHistory> ????????????() {
		ObjectMapper mapper = new ObjectMapper();
		mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
		try {
			List<EventLifeHistory> historyMap = 
					history == null ? 
					null : 
					mapper.readValue(history, new TypeReference<List<EventLifeHistory>>() {});
			return historyMap == null ? new ArrayList<>() : historyMap;
		} catch (IOException e) {
			throw new ReactionRuntimeException("Error during converting the EventLife.history from String to JSON!", e);
		}
	}

	public String historyToString(List<EventLifeHistory> h) {
		if (h == null) {
			return null;
		}
		ObjectMapper mapper = new ObjectMapper();
		mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
		try {
			return mapper./* writerWithDefaultPrettyPrinter(). */writeValueAsString(h);
		} catch (IOException e) {
			throw new ReactionRuntimeException("Error during converting the EventLife.history from String to JSON!", e);
		}
	}

}