package org.reaction.engine.tasks;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.InternalIfElseTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.persistence.service.EventLifeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import lombok.ToString;


@ToString(exclude = {"eventLifeService"})
public class IfElseTaskCommand extends SuperNextCommand {


	private static final Logger LOGGER = LoggerFactory.getLogger(IfElseTaskCommand.class);

	private InternalIfElseTask internalIfElseTask;
	
	@Autowired
	private EventLifeService eventLifeService;
	
	
	public IfElseTaskCommand(InternalIfElseTask internalIfElseTask) {
		this.internalIfElseTask = internalIfElseTask;
	}
	
	
	@Override
	protected void _execute(EventLife eventLife) throws ReactionExecutionFlowException {
		LOGGER.debug("Executing an if-else command. eventLife: {}", eventLife);
		// if the task is an if-else then the previous task has to provide a value that can be used to evaluate the condition in if-else => at this moment the value has to be ready to evaluate the condition in 'if'
		// the 'value' has to be retrieved from EventLife
		// TODO but it is stored in the previous eventLife record (at the external command)
		EventLife prevEventLife = eventLifeService.getEventLifeByOrderAndEvent(eventLife.getOrder(), eventLife.getEvent());
		if (prevEventLife == null) {
			throw new ReactionExecutionFlowException("The eventLife ("+eventLife.getId()+") contains an if-else task but an external command doesn't precede it!");
		}
		String value = prevEventLife.getResult();
		// comparing the value in EventLife and the ifValue in TaskEntity
		boolean inIf = evaluate(value);
		// updating the EventLife with FINISHED
//		//   first adding the current state to the history
//		Map<String, Object> historyRec = new HashMap<>();
//		historyRec.put("date", eventLife.getDate());
//		historyRec.put("eventStatus", eventLife.getEventStatus());
//		historyRec.put("comment", inIf ? "Executing the 'if' branch" : "Executing the 'else' branch");
//		List<Map<String, Object>> historyMap = eventLife.historyToMap();
//		historyMap.add(historyRec);
		//   and then altering the EventLife
		eventLife.setDate(Calendar.getInstance());
		eventLife.setEventStatus(EventStatusEnum.FINISHED);
//		eventLife.setHistory(eventLife.historyToString(historyMap));
		eventLifeService.save(eventLife);
				
		if (inIf) {
			LOGGER.debug("It is true: {} {} {}", value, internalIfElseTask.getIfOperation().getMark(), internalIfElseTask.getIfValue());
			next(internalIfElseTask.getFirstCommandInIf().getSuperTask().getId());
		} 
		else {
			LOGGER.debug("It NOT is true: {} {} {}", value, internalIfElseTask.getIfOperation().getMark(), internalIfElseTask.getIfValue());
			next(internalIfElseTask.getFirstCommandInElse().getSuperTask().getId());
		}
	}
	
	
	private boolean evaluate(String value) {
		if (value == null || value.length() == 0) {
			throw new ReactionRuntimeException("The response value in Task entity is null or empty (it might mean that the external command didn't respond with a value for the if-else task)!");
		}
		// converting the values to their type
		Object convertedValue = convert(value);
		Object convertedIfValue = convert(internalIfElseTask.getIfValue(), convertedValue.getClass());
		// getting the comparison int
		int comparison = compareTo(convertedValue, convertedIfValue);
		// return the boolean value
		return internalIfElseTask.getIfOperation().evaluate(comparison);
	}


	private int compareTo(Object convertedValue, Object convertedIfValue) {
		if (convertedValue instanceof Double && convertedIfValue instanceof Double) {
			return ((Double)convertedValue).compareTo((Double)convertedIfValue);
		} else if (convertedValue instanceof String && convertedIfValue instanceof String) {
			return ((String)convertedValue).compareTo((String)convertedIfValue);
		} else {
			LOGGER.error("convertedValue = {}, convertedValue.type = {}", convertedValue, convertedValue.getClass());
			LOGGER.error("convertedIfValue = {}, convertedIfValue.type = {}", convertedIfValue, convertedIfValue.getClass());
			throw new ReactionRuntimeException("The two values have different types!");
		}
	}
	
	
	private <T> Object convert(String value, Class<T>... clazz) {
		if (clazz.length > 0) {
			try {
				if (clazz[0] == Double.class) {
					return Double.valueOf(value);
				} else if (clazz[0] == String.class) {
					return value;
				} else {
					throw new ReactionRuntimeException("Unknown clazz: " + clazz[0].getName() + "!");
				}
			} catch(NumberFormatException nfe) {
				throw new ReactionRuntimeException("The output value (type: " + clazz[0].getName() + ") and the 'if' value (value: " + value + ") don't have the same type!");
			}
		}
		try {
			return Double.valueOf(value);
		} catch(NumberFormatException nfe) {
			//throw new ReactionRuntimeException("The value '" + value + "' is neither a dateTime (yyy-MM-dd HH:mm:ss) nor a date (yyyy-MM-dd) nor a double value!");
			return value;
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
