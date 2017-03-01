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
//	private String history;
	private String errorMessage;
	private Event event;
	private SuperCommand task;

//	public List<Map<String, Object>> historyToMap() {
//		ObjectMapper mapper = new ObjectMapper();
//		mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
//		try {
//			List<Map<String, Object>> historyMap = history == null ? null : mapper.readValue(history, new TypeReference<List<Map<String,?>>>(){});
//			return historyMap == null ? new ArrayList<>() : historyMap;
//		} catch (IOException e) {
//			throw new ReactionRuntimeException("Error during converting the EventLife.history from String to JSON!", e);
//		}
//	}
//
//	public String historyToString(List<Map<String, Object>> h) {
//		if (h == null) {
//			return null;
//		}
//		ObjectMapper mapper = new ObjectMapper();
//		mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
//		try {
//			return mapper./*writerWithDefaultPrettyPrinter().*/writeValueAsString(h);
//		} catch (IOException e) {
//			throw new ReactionRuntimeException("Error during converting the EventLife.history from String to JSON!", e);
//		}
//	}

}