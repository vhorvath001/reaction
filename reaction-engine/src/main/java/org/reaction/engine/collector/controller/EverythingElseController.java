package org.reaction.engine.collector.controller;

import java.util.Calendar;
import java.util.Map;

import org.reaction.common.contants.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.support.CronSequenceGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/utils")
public class EverythingElseController {

	private static final Logger LOGGER = LoggerFactory.getLogger(EverythingElseController.class);
	
	// I have to send the cron in the request body as I cannot encode the / character (getting back 400 Bad Request) -> http://stackoverflow.com/questions/4069002/receive-an-http-400-error-if-2f-is-part-of-the-get-url-in-jboss
	@RequestMapping(value = "/cron/nextrun", method = RequestMethod.GET)
	public @ResponseBody String getNextRun(@RequestBody Map<String,String> cron) {
		LOGGER.info("A request arrived to get the next run date of the following cron expression. cron={}", cron);
		CronSequenceGenerator cronSequenceGenerator = new CronSequenceGenerator(cron.get("cron"));
		Calendar next = Calendar.getInstance();
		next.setTime(cronSequenceGenerator.next(Calendar.getInstance().getTime()));
		return Constants.getDateFormat().format(next.getTime());
	}

}
