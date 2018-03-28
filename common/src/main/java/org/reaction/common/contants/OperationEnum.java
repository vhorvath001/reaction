package org.reaction.common.contants;

import java.util.function.Function;

public enum OperationEnum {

	GREATER_THAN(">", x -> x > 0),
	GREATER_THAN_OR_EQUAL_TO(">=" , x -> x > 0 || x == 0),
	EQUAL_TO("=", x -> x == 0),
	NOT_EQUAL_TO("!=", x -> x != 0),
	LESS_THAN_OR_EQUAL_TO("<=", x -> x < 0 || x == 0),
	LESS_THAN("<", x -> x < 0);
	
	private String mark;
	private Function<Integer, Boolean> evalFunct;
	
	private OperationEnum(String mark, Function<Integer, Boolean> evalFunct) {
		this.mark = mark;
		this.evalFunct = evalFunct;
	}
	
	public String getMark() {
		return mark;
	}
	
	public boolean evaluate(int comparison) {
		return evalFunct.apply(comparison);
	}
	
}
