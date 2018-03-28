package org.reaction.engine.tasks;

import java.util.Calendar;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.InternalIfElseTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.exception.ReactionRuntimeException;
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
		LOGGER.info ("\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++"+
		             "\n  COMMAND EXECUTION: Executing an if-else command. eventLife: {}"+
		             "\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++", eventLife);
		checkCommandProperties();
		// if the task is an if-else then the previous task has to provide a value that can be used to evaluate the condition in if-else => at this moment the value has to be ready to evaluate the condition in 'if'
		// the 'value' has to be retrieved from EventLife
		// TODO but it is stored in the previous eventLife record (at the external command)
		EventLife prevEventLife = eventLifeService.getEventLifeByOrderAndEvent(eventLife.getOrder(), eventLife.getEvent());
		if (prevEventLife == null) {
			throw new ReactionExecutionFlowException("The eventLife ("+eventLife.getId()+") contains an if-else task but an external command doesn't precede it!");
		}
		String value = prevEventLife.getExtractedValue();
		// comparing the value in EventLife and the ifValue in TaskEntity
		boolean inIf = evaluate(value);
		// updating the EventLife with FINISHED
		eventLife.setEventDate(Calendar.getInstance());
		eventLife.setEventStatus(EventStatusEnum.FINISHED);
		eventLife.addToHistory();
		eventLifeService.save(eventLife);
				
		if (inIf) {
			LOGGER.debug("It is true: {} {} {}", value, internalIfElseTask.getIfOperation().getMark(), internalIfElseTask.getIfValue());
			if (internalIfElseTask.getFirstCommandInIf() != null) {
				next(internalIfElseTask.getFirstCommandInIf().getSuperTask().getId());
			} else {
				next(null);
			}
		} 
		else {
			LOGGER.debug("It NOT is true: {} {} {}", value, internalIfElseTask.getIfOperation().getMark(), internalIfElseTask.getIfValue());
			if (internalIfElseTask.getFirstCommandInElse() != null) {
				next(internalIfElseTask.getFirstCommandInElse().getSuperTask().getId());
			} else {
				next(null);
			}
		}
	}
	
	
	private boolean evaluate(final String _value) {
		String value = _value;
		if (value == null || value.length() == 0) {
			value = "";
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
		} else if (convertedValue instanceof String && convertedIfValue instanceof String) {
			return ((String)convertedValue).compareTo((String)convertedIfValue);
		} else {
			LOGGER.error("convertedValue = {}, convertedValue.type = {}", convertedValue, convertedValue.getClass());
			LOGGER.error("convertedIfValue = {}, convertedIfValue.type = {}", convertedIfValue, convertedIfValue.getClass());
			throw new ReactionRuntimeException("The two values have different types!");
		}
	}
	
	
	private <T> Object convert(String value) {
		if (internalIfElseTask.getIfValueNumber() != null && internalIfElseTask.getIfValueNumber()) {
			// convert the value to number
			try {
				return Double.valueOf(value);
			} catch(NumberFormatException nfe) {
				throw new ReactionRuntimeException("The value '" + value + "' has to be a number but it is not!");
			}
		} else {
			// leave the value as string
			return value;
		}
	}
	

	private void checkCommandProperties() {
        if (internalIfElseTask.getIfOperation() == null) {
			throw new ReactionRuntimeException("Operation of the IF-ELSE condition is not defined!");
        }
        if (internalIfElseTask.getIfValue() == null || internalIfElseTask.getIfValue().length() == 0) {
			throw new ReactionRuntimeException("Value of the IF-ELSE condition is not defined!");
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
