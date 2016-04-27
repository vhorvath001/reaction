package org.reaction.worker.constants;

public enum LogHeaderPatternTypeEnum {

	DATE("DATE"),
	LOGLEVEL("LOGLEVEL"),
	COMPONENT("COMPONENT"),
	ERRORCODE("ERRORCODE"),
	MESSAGE("MESSAGE"),
	CLASS("CLASS"),
	UNKNOWN("UNKNOWN");
	
	private String value = null;

	private LogHeaderPatternTypeEnum(String value) {
		this.value = value;
	}
	
	public String getValue() {
		return value;
	}
	
}
