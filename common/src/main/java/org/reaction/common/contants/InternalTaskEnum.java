package org.reaction.common.contants;

public enum InternalTaskEnum {

	IF_ELSE("If-else internal task"),
	SLEEPING("Sleeping internal task"),
	EXTERNAL("External task");
	
	private String desc;
	
	private InternalTaskEnum(String desc) {
		this.desc = desc;
	}
	
	public String getDescription() {
		return desc;
	}
	
}
