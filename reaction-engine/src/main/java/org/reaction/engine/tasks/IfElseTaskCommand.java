package org.reaction.engine.tasks;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.reaction.common.contants.OperationEnum;
import org.reaction.common.domain.Command;
import org.reaction.common.exception.ReactionRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IfElseTaskCommand implements Command {


	private static final Logger LOGGER = LoggerFactory.getLogger(IfElseTaskCommand.class);
			
	private OperationEnum ifOperation;
	private String ifValue;
	private List<Command> ifBranchCommands;
	private List<Command> elseBranchCommands;
	
	
	@Override
	public String execute(String value) {
		// if the task is an if-else then the previous task has to provide a value that can be used to evaluate the condition in if-else => at this moment the value has to be ready
		// evaluate the condition in 'if'
		// if the condition is true then execute the 'if' commands
		String returnedValue = null;
		if (evaluate(value)) {
			for(Command task : ifBranchCommands) {
				returnedValue = task.execute(returnedValue);
			}
		} 
		// otherwise execute the 'else' commands
		else {
			for(Command task : elseBranchCommands) {
				returnedValue = task.execute(returnedValue);
			}
		}
		return returnedValue;
	}
	
	
	private boolean evaluate(String value) {
		// converting the values to their type
		Object convertedValue = convert(value);
		Object convertedIfValue = convert(ifValue);
		// getting the comparison int
		int comparison = compareTo(convertedValue, convertedIfValue);
		// return the boolean value
		return ifOperation.evaluate(comparison);
	}


	private int compareTo(Object convertedValue, Object convertedIfValue) {
		if (convertedValue instanceof Double && convertedIfValue instanceof Double) {
			return ((Double)convertedValue).compareTo((Double)convertedIfValue);
		} else if (convertedValue instanceof Date && convertedIfValue instanceof Date) {
			return ((Date)convertedValue).compareTo((Date)convertedIfValue);
		} else {
			LOGGER.error("convertedValue = {}, convertedValue.type = {}", convertedValue, convertedValue.getClass());
			LOGGER.error("convertedIfValue = {}, convertedIfValue.type = {}", convertedIfValue, convertedIfValue.getClass());
			throw new ReactionRuntimeException("The two values have different types!");
		}
	}
	
	
	private Object convert(String value) {
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
			return dateTimeFormat.parse(value);
		} catch(ParseException pe) {
			try {
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(dateFormat.parse(value));
				calendar.set(Calendar.HOUR_OF_DAY, 0);
				calendar.set(Calendar.MINUTE, 0);
				calendar.set(Calendar.SECOND, 0);
				calendar.set(Calendar.MILLISECOND, 0);
				return calendar.getTime();
			} catch(ParseException pe2) {
				try {
					return Double.valueOf(value);
				} catch(NumberFormatException nfe) {
					throw new ReactionRuntimeException("The value '" + value + "' is not a dateTime (yyy-MM-dd HH:mm:ss), a date (yyyy-MM-dd) or a double value!");
				}
			}
			
		}
	}
	
}
