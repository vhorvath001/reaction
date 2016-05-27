package org.reaction.engine.tasks;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.InternalSleepingTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.common.exception.ReactionWorkflowException;
import org.reaction.engine.persistence.service.EventLifeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import lombok.ToString;


@ToString(exclude = {"internalSleepingTask"})
public class SleepingTaskCommand extends SuperNextCommand {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(SleepingTaskCommand.class);

	private InternalSleepingTask internalSleepingTask;

	@Autowired
	private EventLifeService eventLifeService;
	
	
	public SleepingTaskCommand(InternalSleepingTask internalSleepingTask) {
		this.internalSleepingTask = internalSleepingTask;
	}
	

	@Override
	protected void _execute(EventLife eventLife) throws ReactionWorkflowException {
		LOGGER.debug("Executing an sleeping command. \n{}", eventLife);
		// TODO handle the following in the web UI too!
		if (internalSleepingTask.getMs() > 10000) {
			throw new ReactionRuntimeException("The sleeping time cannot be more than 10 secs!");
		}
		// sleeping
		try {
			Thread.sleep(internalSleepingTask.getMs());
		} catch (InterruptedException e) {
			throw new ReactionRuntimeException("Exception during the sleeping task!", e);
		}
		// updating the EventLife with FINISHED
		//   first adding the current state to the history
		Map<String, Object> historyRec = new HashMap<>();
		historyRec.put("date", eventLife.getDate());
		historyRec.put("eventStatus", eventLife.getEventStatus());
		List<Map<String, Object>> historyMap = eventLife.historyToMap();
		historyMap.add(historyRec);
		//   and then altering the EventLife
		eventLife.setDate(Calendar.getInstance());
		eventLife.setEventStatus(EventStatusEnum.FINISHED);
		eventLife.setHistory(eventLife.historyToString(historyMap));
		eventLifeService.save(eventLife);
		
		// calling the next task
		next(null);
	}


	@Override
	public SuperTask getSuperTask() {
		return internalSleepingTask;
	}
	 
}