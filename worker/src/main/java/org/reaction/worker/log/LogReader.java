package org.reaction.worker.log;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import org.reaction.common.contants.Constants;
import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.domain.Systm;
import org.reaction.worker.call.RestClient;
import org.reaction.worker.inputstream.TailInputStream;
import org.reaction.worker.storage.Storage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class LogReader implements Runnable {

	
	private static ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext(Constants.APPLICATION_CONTEXT_PATH);
	private static final Logger LOGGER = LoggerFactory.getLogger(LogReader.class);
	
	private Storage storage = null;
	private RestClient restClient = null;
	
	private Systm systm = null;
	
	
	@Override
	public void run() {
		try (
				// initialising the InputStream
				TailInputStream tailInputStream = (TailInputStream) context.getBean("tailInputStream", new File(systm.getLogPath()));
			    InputStreamReader readerIn = new InputStreamReader(tailInputStream);
			    BufferedReader in = new BufferedReader(readerIn);
			) {
		    List<String> readLines = new ArrayList<>();
		    
		    // the thread has to run until the systm exists in the storage.observedSystems (e.g. if the systm (logfile) was removed on server side then it doesn't have to be watched anymore)
			while (storage.getObservedSystems().get(systm.getName()) != null) {
				// reading all the lines from file that have just been written
			    String line = null;
			    while ((line = in.readLine()) != null) {
			    	readLines.add(line);
			    }
			    
			    // searching for the header in readLines, getting the log level and sending the log message if level >= systm.logLevel
			    LogAnalyzer logAnalyzer = (LogAnalyzer)context.getBean("logAnalyzer", systm);
			    readLines.stream().forEach(l -> {
			    	if (logAnalyzer.process(l)) {
			    		// examine the log level and send if it has to be sent
			    		LogLevelEnum logLevel = LogLevelEnum.convert(logAnalyzer.getLogLevel().toUpperCase());
			    		if (logLevel.isHigerOrEqual(systm.getLogLevel())) {
			    			// send it to the engine
			    			restClient.reportEvent(l, logLevel, systm.getId());
			    		}
			    	}
			    });
			    
			    readLines.clear();
			    // waiting for a 5 sec: if too low value -> the application cannot write the whole log to the file before the reading, too high value: big delay
			    Thread.sleep(5000);
			}
		} catch(Throwable t) {
			LOGGER.error("Error during the run of LogReader! \n{}\n{}", systm, t);
		}
	}

	
	public LogReader setSystm(Systm systm) {
		this.systm = systm;
		return this;
	}
	

	public void setStorage(Storage storage) {
		this.storage = storage;
	}

	public void setRestClient(RestClient restClient) {
		this.restClient = restClient;
	}
	
}