package org.reaction.engine.collector.controller;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.engine.persistence.service.CommandsToBeExecutedService;
import org.reaction.engine.persistence.service.ErrorSourceService;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.tasks.ExternalTaskCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;


@Controller
@RequestMapping("/worker")
public class WorkerController {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(WorkerController.class);
			
	@Autowired
	private ErrorSourceService errorSourceService;
	@Autowired
	private EventLifeService eventLifeService;
	@Autowired
	private CommandsToBeExecutedService commandsToBeExecutedService;
	
	
	@RequestMapping(value = "/event", method = RequestMethod.POST, consumes = "application/json")
	public @ResponseBody String reportEvent(@RequestBody Map<String, String> request) {
		LOGGER.info("An event has just arrived: {}", request);
		// searching for an ErrorSource record -> checking if the error is registered in the database and action (workflow) should be taken
		Event event = Event.builder()
				           .host(request.get("host"))
				           .message(request.get("message")).build();
		return errorSourceService.search(event);
	}
	
	
	// the worker polls this endpoint to check if there is a command to be executed (the server doesn't send request to the worker i.e. no server has to be set up in the worker)
	@RequestMapping(value = "command", method = RequestMethod.GET)
	public List<Map<String,String>> checkCommand(String host) {
		// querying and updating (executed=true) the CommandsToBeExecuted for the specific host
		List<CommandsToBeExecuted> listCommandsToBeExecuted = commandsToBeExecutedService.processCommandsToBeExecuted(host);
		// updating the status of EventLife to STARTED
		listCommandsToBeExecuted.stream().forEach(c -> {
			EventLife eventLife = c.getEventLife();
			eventLife.setEventStatus(EventStatusEnum.STARTED);
			eventLifeService.save(eventLife);
		});
		// building the list of maps to be sent back
		return listCommandsToBeExecuted.stream().map(c -> {
			// creating a map from CommandsToBeExecuted 
			Map<String,String> m = new HashMap<>();
			m.put("eventLifeId", Long.toString(c.getEventLife().getId()));
			ExternalTaskCommand etc = (ExternalTaskCommand) c.getEventLife().getTask();
			m.put("command", ((ExternalTask)etc.getSuperTask()).getCommand() );
			return m;
		}).collect(Collectors.toList());
	}
	
	
	// the external tasks are executed asynchronously -> the worker can send the result of the external task via this endpoint
	@RequestMapping(value = "commandResult", method = RequestMethod.POST)
	public void getCommandResult(Map<String,String> commandResult) {
		// save the result of the command and update the status of EventLife record
		Long eventLifeId = Long.valueOf(commandResult.get("eventLifeId"));
		String result = commandResult.get("result");
		EventLife eventLife = eventLifeService.getEventLife(eventLifeId);
		eventLife.setResult(result);
		eventLife.setEventStatus(EventStatusEnum.FINISHED);
		eventLifeService.save(eventLife);
		// call the next() method of the current Command
		eventLife.getTask().next(null);
	}
	
}
