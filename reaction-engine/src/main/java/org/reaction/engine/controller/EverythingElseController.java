package org.reaction.engine.controller;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import org.reaction.common.contants.Constants;
import org.reaction.common.domain.Systm;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.common.log.LogAnalyzer;
import org.reaction.engine.persistence.service.SystmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.scheduling.support.CronSequenceGenerator;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/utils", produces = MediaType.APPLICATION_JSON_VALUE)
public class EverythingElseController {

	private static final Logger LOGGER = LoggerFactory.getLogger(EverythingElseController.class);
	
	@Autowired
	private ApplicationContext applicationContext;
	@Autowired
	private SystmService systmService; 
	
	// I have to send the cron in the request body as I cannot encode the / character (getting back 400 Bad Request) -> http://stackoverflow.com/questions/4069002/receive-an-http-400-error-if-2f-is-part-of-the-get-url-in-jboss
	@RequestMapping(value = "/cron/nextrun", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody String getNextRun(@RequestBody Map<String,String> cron) {
		LOGGER.info("A request arrived to get the next run date of the following cron expression. cron={}", cron);
		CronSequenceGenerator cronSequenceGenerator = new CronSequenceGenerator(cron.get("cron"));
		Calendar next = Calendar.getInstance();
		next.setTime(cronSequenceGenerator.next(Calendar.getInstance().getTime()));
		return Constants.getDateFormat().format(next.getTime());
	}

	
	// on the system admin GUI the user can check if the built log header pattern is correct -> specifying a log entry and check if the pattern matches
	// I have to send the log entry in the request body as it can be long
	@RequestMapping(value = "/logheaderpattern/check", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody Map<String, Object> checkLogHeaderPattern(@RequestBody Map<String,String> request) {
		Map<String, Object> result = new HashMap<>();
		LOGGER.info("A request arrived to check the log header pattern. request={}", request);
		String logEntry = request.get("logEntry");
		String systemId = request.get("systemId");
		// loading the system
		Systm system = systmService.getSystm(Long.valueOf(systemId));
		// call the log analyzer
		LogAnalyzer logAnalyzer = applicationContext.getBean("logAnalyzer", LogAnalyzer.class);
		logAnalyzer.setSystm(system);
		boolean found = logAnalyzer.process(logEntry);
		// build the response
		result.put("found", found);
		if (found) {
			if (logAnalyzer.getLogLevel() != null) {
				result.put("logLevel", logAnalyzer.getLogLevel());
			}
			if (logAnalyzer.getDateTime() != null) {
				result.put("date", logAnalyzer.getDateTime().toString());
			}
			if (logAnalyzer.getUnknown() != null) {
				result.put("unknown", logAnalyzer.getUnknown());
			}
		}
		LOGGER.debug("The result is {}", result);
		return result;
	}
	
	
	@RequestMapping(value = "/maintenancewindow/next", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody String getNextInMaintenaceWindow(@RequestBody Map<String,String> request) {
		LOGGER.info("A request arrived to get the next date in maintenance window. request={}", request);
		Long systmId = null;
		try {
			systmId = Long.valueOf(request.get("systmId").toString());
		} catch(Exception e) {
			throw new ReactionRuntimeException("The 'systmId' cannot be found in the request!", e);
		}
		Systm system = systmService.getSystm(systmId);
		String next = Constants.getDateFormat().format(system.getMaintenanceWindow().nextInMaintenanceWindow().getTime());
		LOGGER.debug("The result is {}", next);
		return next;
	}
}
