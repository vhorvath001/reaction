package org.reaction.common.domain;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.exception.ReactionRuntimeException;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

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
	private String history;
	private Event event;
	private SuperCommand task;

	public List<Map<String, Object>> historyToMap() {
		ObjectMapper mapper = new ObjectMapper();
		mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
		try {
			List<Map<String, Object>> historyMap = history == null ? null : mapper.readValue(history, new TypeReference<List<Map<String,?>>>(){});
			return historyMap == null ? new ArrayList<>() : historyMap;
		} catch (IOException e) {
			throw new ReactionRuntimeException("Error during converting the EventLife.history from String to JSON!", e);
		}
	}

	public String historyToString(List<Map<String, Object>> h) {
		if (h == null) {
			return null;
		}
		ObjectMapper mapper = new ObjectMapper();
		mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
		try {
			return mapper./*writerWithDefaultPrettyPrinter().*/writeValueAsString(h);
		} catch (IOException e) {
			throw new ReactionRuntimeException("Error during converting the EventLife.history from String to JSON!", e);
		}
	}

}