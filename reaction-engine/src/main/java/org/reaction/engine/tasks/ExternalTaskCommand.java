package org.reaction.engine.tasks;

import java.util.Calendar;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.service.CommandsToBeExecutedService;
import org.reaction.engine.persistence.service.EventLifeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import lombok.ToString;


@ToString(exclude = {"commandsToBeExecutedService", "eventLifeService"})
public class ExternalTaskCommand extends SuperNextCommand {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(ExternalTaskCommand.class);
	
	private ExternalTask externalTask;
	
	@Autowired
	private CommandsToBeExecutedService commandsToBeExecutedService;
	@Autowired
	private EventLifeService eventLifeService;
	
	
	public ExternalTaskCommand(ExternalTask externalTask) {
		this.externalTask = externalTask;
	}
	
	
	@Override
	// the external commands are executed asynchronously => only save the CommandsToBeExecuted to DB here and the worker will poll the WorkerController.checkCommand(...)
	protected void _execute(EventLife eventLife) {
		LOGGER.info ("\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++"+
		             "\n  COMMAND EXECUTION: Executing an external command, i.e. storing the record to database. \n{}"+
		             "\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++", eventLife);
		checkCommandProperties();
		// storing the external task in the COMMANDS_TO_BE_EXECUTED table -> the record will be read in WorkerController.checkCommand(...)
		CommandsToBeExecuted d = CommandsToBeExecuted.builder()
													 .executed(false)
													 .eventLife(eventLife).build();
		commandsToBeExecutedService.save(d);
		
		// updating the EventLife to WAITING_FOR_EXECUTION
		eventLife.setEventDate(Calendar.getInstance());
		eventLife.setEventStatus(EventStatusEnum.WAITING_FOR_EXECUTION);
		eventLife.addToHistory();
		EventLife savedEventLife = eventLifeService.save(eventLife);
		LOGGER.debug("The EvenLife is updated: \n{}", savedEventLife);
	}


	private void checkCommandProperties() {
        if (externalTask.getCommand() == null || externalTask.getCommand().length() == 0) {
			throw new ReactionRuntimeException("Command of the external task is not defined!");
        }
        if (externalTask.getHost() == null || externalTask.getHost().length() == 0) {
			throw new ReactionRuntimeException("Host of the external task is not defined!");
        }
	}

	
	@Override
	public SuperTask getSuperTask() {
		return externalTask;
	}

		
}