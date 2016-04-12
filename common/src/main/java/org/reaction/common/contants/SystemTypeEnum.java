package org.reaction.common.contants;

public enum SystemTypeEnum {

	APPLICATION("Application"),
	GROUP("Group"),
	LOG_FILE("Log file");
	
	private String desc;
	
	private SystemTypeEnum(String desc) {
		this.desc = desc;
	}
	
	public String getDesc() {
		return desc;
	}
	
}
