package org.reaction.engine.tasks;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.InternalIfElseTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class IfElseTaskCommand extends SuperNextCommand {


	private static final Logger LOGGER = LoggerFactory.getLogger(IfElseTaskCommand.class);

	private InternalIfElseTask internalIfElseTask;
	
	
	public IfElseTaskCommand(InternalIfElseTask internalIfElseTask) {
		this.internalIfElseTask = internalIfElseTask;
	}
	
	
	@Override
	protected void _execute(EventLife eventLife) {
		// if the task is an if-else then the previous task has to provide a value that can be used to evaluate the condition in if-else => at this moment the value has to be ready to evaluate the condition in 'if'
		// the 'value' has to be retrieved from EventLife
		String value = eventLife.getResult();
		// comparing the value in EventLife and the ifValue in TaskEntity
		if (evaluate(value)) {
			next(internalIfElseTask.getFirstCommandInIf().getSuperTask().getId());
		} 
		else {
			next(internalIfElseTask.getFirstCommandInElse().getSuperTask().getId());
		}
	}
	
	
	private boolean evaluate(String value) {
		if (value == null || value.length() == 0) {
			throw new ReactionRuntimeException("The response value in Task entity is null or empty (it might mean that the external command didn't respond with a value for the if-else task)!");
		}
		// converting the values to their type
		Object convertedValue = convert(value);
		Object convertedIfValue = convert(internalIfElseTask.getIfValue());
		// getting the comparison int
		int comparison = compareTo(convertedValue, convertedIfValue);
		// return the boolean value
		return internalIfElseTask.getIfOperation().evaluate(comparison);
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
					throw new ReactionRuntimeException("The value '" + value + "' is neither a dateTime (yyy-MM-dd HH:mm:ss) nor a date (yyyy-MM-dd) nor a double value!");
				}
			}
			
		}
	}
	

	public InternalIfElseTask getInternalIfElseTask() {
		return internalIfElseTask;
	}


	@Override
	public SuperTask getSuperTask() {
		return internalIfElseTask;
	}


}
