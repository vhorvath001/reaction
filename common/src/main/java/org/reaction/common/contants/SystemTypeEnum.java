package org.reaction.common.contants;

public enum SystemTypeEnum {

	GROUP("Group"),
	ITEM("Item");
	
	private String desc;
	
	private SystemTypeEnum(String desc) {
		this.desc = desc;
	}
	
	public String getDesc() {
		return desc;
	}
	
}
