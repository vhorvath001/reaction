package org.reaction.engine.tasks;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.engine.persistence.service.CommandsToBeExecutedService;
import org.reaction.engine.persistence.service.EventLifeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import lombok.ToString;


@ToString(exclude = {"commandsToBeExecutedService"})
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
		LOGGER.info("Executing an external command, i.e. storing the record to database. \n{}", eventLife);
		// storing the external task in the COMMANDS_TO_BE_EXECUTED table -> the record will be read in WorkerController.checkCommand(...)
		CommandsToBeExecuted d = CommandsToBeExecuted.builder()
													 .executed(false)
													 .eventLife(eventLife).build();
		/*CommandsToBeExecuted savedD = */commandsToBeExecutedService.save(d);
//		LOGGER.trace("The saved CommandsToBeExecutedEntity is {}", savedD);
		
		// updating the EventLife with WAITING_FOR_EXECUTION
//		//   first adding the current state to the history
//		Map<String, Object> historyRec = new HashMap<>();
//		historyRec.put("date", eventLife.getDate());
//		historyRec.put("eventStatus", eventLife.getEventStatus());
//		List<Map<String, Object>> historyMap = eventLife.historyToMap();
//		historyMap.add(historyRec);
		//   and then altering the EventLife
		eventLife.setDate(Calendar.getInstance());
		eventLife.setEventStatus(EventStatusEnum.WAITING_FOR_EXECUTION);
//		eventLife.setHistory(eventLife.historyToString(historyMap));
		EventLife savedEventLife = eventLifeService.save(eventLife);
		LOGGER.debug("The EvenLife is updated: \n{}", savedEventLife);
	}


	@Override
	public SuperTask getSuperTask() {
		return externalTask;
	}

		
}