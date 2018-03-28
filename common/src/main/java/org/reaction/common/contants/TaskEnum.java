package org.reaction.common.contants;

public enum TaskEnum {

	IF_ELSE("If-else internal task"),
	EXTERNAL("External task"),
	EMAIL_SENDING("Email sending task"),
	FAILURE("Failing the flow task");
	
	private String desc;
	
	private TaskEnum(String desc) {
		this.desc = desc;
	}
	
	public String getDescription() {
		return desc;
	}
	
}