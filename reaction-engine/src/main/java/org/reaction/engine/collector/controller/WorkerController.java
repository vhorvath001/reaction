package org.reaction.engine.collector.controller;


import org.reaction.common.domain.Event;
import org.reaction.engine.persistence.service.ErrorSourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class WorkerController {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(WorkerController.class);
			
	@Autowired
	private ErrorSourceService errorSourceService;
	
	
	@RequestMapping(value = "event", method = RequestMethod.POST)
	public void reportEvent(Event event) {
		LOGGER.info("An event has just arrived: {}", event.toString());
		errorSourceService.search(event);
	}
	
	
	// the worker polls this endpoint to check if there is a command to be executed (the server doesn't send request to the worker i.e. no server has to be set up in the worker)
	@RequestMapping(value = "command", method = RequestMethod.GET)
	public Object checkCommand(String host) {
		// TODO implement!
		return null;
	}
	
	
	// the external tasks are executed asynchnronously -> the worker can send the result of the external task via this endpoint
	@RequestMapping(value = "commandResult", method = RequestMethod.POST)
	public void getCommandResult(Object commandResult) {
		// TODO implement!
		// save the result of the command and update the status of EventLife record
		// call the next() method of the current Command
	}
	
}
