package org.reaction.common.contants;

public enum TaskEnum {

	IF_ELSE("If-else task"),
	COMMAND_BY_WORKER("Comand executed by the Reaction Worker task"),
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