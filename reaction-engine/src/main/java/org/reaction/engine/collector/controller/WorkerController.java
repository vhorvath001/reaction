package org.reaction.engine.collector.controller;


import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.Systm;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.service.CommandsToBeExecutedService;
import org.reaction.engine.persistence.service.ErrorDetectorService;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.SystmService;
import org.reaction.engine.service.EventMachineService;
import org.reaction.engine.tasks.ExternalTaskCommand;
import org.reaction.engine.utils.ErrorHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;


@Controller
@RequestMapping("/worker")
public class WorkerController extends ParentController {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(WorkerController.class);
			
	@Autowired
	private ErrorDetectorService errorDetectorService;
	@Autowired
	private EventLifeService eventLifeService;
	@Autowired
	private CommandsToBeExecutedService commandsToBeExecutedService;
	@Autowired
	private SystmService systmService;
	@Autowired
	private EventMachineService eventMachineService;
	@Autowired
	private ErrorHandler errorHandler;
	
	
	@RequestMapping(value = "/event", method = RequestMethod.POST, consumes = "application/json")
	public @ResponseBody String reportEvent(@RequestBody Map<String, String> eventMap) throws ReactionExecutionFlowException {
		LOGGER.info("An event has just arrived: \n{}", eventMap);
		// searching for an ErrorDetector record -> checking if the error is registered in the database and action (executionFlow) should be taken
		String message = eventMap.get("message");
		Long systmId = null;
		try {
			systmId = Long.valueOf(eventMap.get("systmId"));
		} catch(NumberFormatException nfe) {
			throw new ReactionRuntimeException("The 'systmId' cannot be found in the request!");
		}
		LogLevelEnum logLevel = LogLevelEnum.convert(eventMap.get("logLevel"));
		
		Event event = Event.builder()
				           .logLevel(logLevel )
				           .identifier(UUID.randomUUID().toString())
				           .systmId(systmId)
				           .initiatedBy(EventInitiatorEnum.BY_LOG)
				           .message(message).build();
		LOGGER.debug("I built the following Event: \n{}", event);
		ErrorDetector errorDetector = errorDetectorService.search(event);
		// process the event -> start a executionFlow or ignore the event
		if (errorDetector != null) {
			LOGGER.debug("I have found the following ErrorDetector for the event: \n{}", errorDetector);
			event.setErrorDetector(errorDetector);
			eventMachineService.processEvent(event);
		} else {
			LOGGER.info("No ErrorDetector record belongs to arrived event => it cannot be processed, it will be ignored.");
		}
		return OK;
	}
	
	
	// the worker polls this endpoint to check if there is a command to be executed (the server doesn't send request to the worker 
	//    i.e. no server has to be set up in the worker)
	@RequestMapping(value = "/command/{host}", method = RequestMethod.POST)
	public @ResponseBody List<Map<String,String>> checkCommand(@PathVariable String host) {
		LOGGER.info("A request has just come from the host {} to check if there is any command to be executed.", host);
		// querying and updating (executed=true) the CommandsToBeExecuted for the specific host
		List<CommandsToBeExecuted> listCommandsToBeExecuted = commandsToBeExecutedService.processCommandsToBeExecuted(host);
		LOGGER.debug("Commands to be executed are \n{}", listCommandsToBeExecuted.stream().map(CommandsToBeExecuted::toString).collect(Collectors.joining(", ")));
		// updating the status of EventLife to STARTED
		// TODO if there is an exception then the worker won't get records that were set to EXECUTION_STARTED but they are already in the EXECUTION_STARTED state => all the records have to be altered in one transaction!
		listCommandsToBeExecuted.stream().forEach(c -> {
			EventLife eventLife = c.getEventLife();
//			//   first adding the current state to the history
//			Map<String, Object> historyRec = new HashMap<>();
//			historyRec.put("date", eventLife.getDate());
//			historyRec.put("eventStatus", eventLife.getEventStatus());
//			List<Map<String, Object>> historyMap = eventLife.historyToMap();
//			historyMap.add(historyRec);
			//   and then altering the EventLife
			eventLife.setDate(Calendar.getInstance());
			eventLife.setEventStatus(EventStatusEnum.EXECUTION_STARTED);
//			eventLife.setHistory(eventLife.historyToString(historyMap));
			eventLifeService.save(eventLife);
			LOGGER.debug("The following eventLife is stored : {}", eventLife);
		});
		// building the list of maps to be sent back
		List<Map<String,String>> result = listCommandsToBeExecuted.stream().map(c -> {
			// creating a map from CommandsToBeExecuted 
			Map<String,String> m = new HashMap<>();
			m.put("eventLifeId", Long.toString(c.getEventLife().getId()));
			ExternalTaskCommand etc = (ExternalTaskCommand) c.getEventLife().getTask();
			m.put("command", ((ExternalTask)etc.getSuperTask()).getCommand() );
			m.put("outputPattern", ((ExternalTask)etc.getSuperTask()).getOutputPattern() );
			return m;
		}).collect(Collectors.toList());
		LOGGER.debug("The commands to send back are: \n{}", result.stream().map(Map::toString).collect(Collectors.joining(", ")));
		return result;
	}
	
	
	// the external tasks are executed asynchronously -> the worker can send back the result of the external task via this endpoint
	// TODO using PUT instead of POST!!!! this call has to be made to be idempotent!!!!
	@RequestMapping(value = "/command/result", method = RequestMethod.POST, consumes = "application/json")
	public @ResponseBody String setCommandResult(@RequestBody Map<String,String> commandResult) throws ReactionExecutionFlowException {
		LOGGER.info("A command result has arrived! \n{}", commandResult);
		EventLife eventLife = null;
		try {
			// get the date from the req and retrieve the EventLife
			Long eventLifeId = Long.valueOf(commandResult.get("eventLifeId"));
			String result = commandResult.get("result");
			String successful = commandResult.get("successful");
			eventLife = eventLifeService.getEventLife(eventLifeId);
//			// adding the current state to the history
//			Map<String, Object> historyRec = new HashMap<>();
//			historyRec.put("date", eventLife.getDate());
//			historyRec.put("eventStatus", eventLife.getEventStatus());
//			List<Map<String, Object>> historyMap = eventLife.historyToMap();
//			historyMap.add(historyRec);
			// save the result of the command and update the status of EventLife record
			eventLife.setResult(result);
			eventLife.setDate(Calendar.getInstance());
			eventLife.setExtCommandSuccesful(successful.toUpperCase().equals("TRUE"));
			eventLife.setEventStatus(EventStatusEnum.FINISHED);
//			eventLife.setHistory(eventLife.historyToString(historyMap));
			eventLifeService.save(eventLife);
			LOGGER.debug("The following eventLife is stored : {}", eventLife);
			// call the next() method of the current Command if successful
			if (eventLife.getExtCommandSuccesful()) {
				LOGGER.debug("The command was executed successfully so calling the next command.");
				eventLife.getTask().setEventLife(eventLife);
				eventLife.getTask().next(null);
			} else {
				LOGGER.warn("The command WASN'T executed successfully so I terminated the executionFlow.");
				// TODO notify somebody??
			}
			return OK;
		} catch(Throwable t) {
			LOGGER.error("Error happened when processing the event!", t);
			if (eventLife != null) {
				errorHandler.handleError(eventLife.getEvent(), t);
			} else {
				LOGGER.error("The event cannot be retrieved from the database so the error won't be attached to the any of the events!", t);
			}
			return ERROR;
		}
	}
	
	
	// it is called by the worker every 1-10 mins to refresh its cache 
	@RequestMapping(value = "/system/{host}", method = RequestMethod.GET)
	public @ResponseBody List<Systm> refreshSystem(@PathVariable String host) {
		LOGGER.info("The host '{}' wants to refresh its system cache.", host);
		List<Systm> systms = systmService.getSystmByHost(host);
		LOGGER.debug("Systm records to be sent back: \n{}", systms.stream().map(Systm::toString).collect(Collectors.joining("\n")));
		return systms;
	}
}
