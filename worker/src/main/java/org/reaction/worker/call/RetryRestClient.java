package org.reaction.worker.call;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;

import org.reaction.common.contants.LogLevelEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

public class RetryRestClient extends RestClient {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(RetryRestClient.class);
	
	@Value("${application.reader.call.queue-capacity}")
	private int queueCapacity;
	@Value("${?????????}") // in sec!!!!!!!!!!
	private int validInterval;
	@Value("${?????????}") // in millisec!!!!!!!!!!
	private int sleeping;

	private volatile boolean isLoopWorking = false;
	private Queue<Map<String,Object>> queue = new LinkedBlockingQueue<>();
	
	
	@Override
	// retry until 
	//    - there is entry in the queue
	public void sendResult(String eventLifeId, Boolean successful, String output, String extractedValue) {
		Map<String, Object> rec = new HashMap<>();
		rec.put("eventLifeId", eventLifeId);
		rec.put("output", output);
		rec.put("extractedValue", extractedValue);
		rec.put("successful", successful);
		rec.put("date", Calendar.getInstance());
		
		if (addToQueue(rec)) {
			sendIt();
		}
	}
	
	
	@Override
	public void reportEvent(String message, LogLevelEnum logLevel, Long systmId) {
		try {
			super.reportEvent(message, logLevel, systmId);
		} catch(ResourceAccessException|HttpClientErrorException|HttpServerErrorException e) {
			
		}
	}

	
	private void sendIt() {
		if (isLoopWorking) {
			return;
		}
		
		Thread t = new Thread(() -> {
			isLoopWorking = true;
			boolean retry = true;
			while (retry) {
				Map<String, Object> rec = null;
				try {
					rec = queue.peek();
					if (rec != null) {
						// check if it is not too old
						Calendar date = (Calendar)rec.get("date");
						if ((Calendar.getInstance().getTimeInMillis() - date.getTimeInMillis()) / 1000 < validInterval) {
							super.sendResult((String)rec.get("eventLifeId"), 
									         (Boolean)rec.get("successful"), 
									         (String)rec.get("output"), 
									         (String)rec.get("extractedValue"));
						} else {
							LOGGER.warn("The following result of command execution is too old so no need to send it back anymore!\n\teventLifeId={}\n\toutput={}\n\textractedValue={}\n\tsuccessful={}", 
									(String)rec.get("eventLifeId"), (String)rec.get("output"), (String)rec.get("extractedValue"), (Boolean)rec.get("successful"));
						}
						// if the call was successful then remove it from the queue
						queue.poll();
					} else {
						retry = false;
					}
				} catch(ResourceAccessException|HttpClientErrorException|HttpServerErrorException e) {
					LOGGER.error("Warning! The server cannot be called!", e);
					// waiting
					try { Thread.sleep(sleeping); }    catch (Exception e1) { }
				}
			}
			isLoopWorking = false;
		});
		t.start();
	}

	
	// the queue has to be a FIFO
	private boolean addToQueue(Map<String, Object> rec) {
		if (queue.size() < queueCapacity) {
			queue.add(rec);
			return true;
		} else {
			return false;
		}
			
	}
	
}
