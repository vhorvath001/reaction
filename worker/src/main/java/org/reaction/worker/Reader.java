package org.reaction.worker;

import java.util.List;
import java.util.stream.Collectors;

import org.reaction.common.contants.Constants;
import org.reaction.common.domain.Systm;
import org.reaction.worker.call.RestClient;
import org.reaction.worker.log.LogReader;
import org.reaction.worker.storage.Storage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ClassPathXmlApplicationContext;


public class Reader {

	
	private static ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext(Constants.APPLICATION_CONTEXT_PATH);
	private static final Logger LOGGER = LoggerFactory.getLogger(LogReader.class);

	private Storage storage = null;
	private RestClient restClient = null;
	
	
	public static void main(String[] args) throws InterruptedException {
		Reader reader = (Reader) context.getBean("reader");
		try {
			reader.doWhatYouHaveToDo();
		} finally {
			context.close();
		}
	}
	
	
	public void doWhatYouHaveToDo() throws InterruptedException {
		LOGGER.info("The Reader worker thread has been started.");
		while (true) {
			// 1. getting the info from the engine for the specific host
			// call the engine with authentication
			LOGGER.debug("I'll call the engine to get the systems.");
			List<Systm> systms = restClient.getSystms();
			LOGGER.debug("systms: {}", systms.stream().map(Systm::toString).collect(Collectors.joining(", ")));
			
			// 2. start the Log Reader thread(s) -> only if it is new log file
			// 2.1. remove those systems where the system name and the log path match
			List<Systm> systmsToBeObserved = systms.stream().filter(s -> storage.getObservedSystems().get(s.getName()) == null || 
					                                                     !storage.getObservedSystems().get(s.getName()).getLogPath().equals(s.getLogPath()))
															.collect(Collectors.toList());
			LOGGER.debug("Remove those systems where the system name and the log path match. The remaining systems: \n{}", 
					systmsToBeObserved.stream().map(Systm::toString).collect(Collectors.joining(", ")));
			
			// 2.2. if the system name matches but the log path doesn't then there is an existing thread running -> stop it (i.e. remove it from observedSystems; see in LogReader)
			systms.stream().filter(s -> storage.getObservedSystems().get(s.getName()) != null && 
                                        !storage.getObservedSystems().get(s.getName()).getLogPath().equals(s.getLogPath()))
			               .forEach(s -> storage.removedFromObservedSystems(s.getName()));
			// 2.3. if the system name doesn't arrive for a running thread then it was deleted so stop the thread
			systms.stream().filter(s -> storage.getObservedSystems().get(s.getName()) == null )
                           .forEach(s -> storage.removedFromObservedSystems(s.getName()));
			LOGGER.debug("If the system name matches but the log path doesn't then there is an existing thread running -> stop it. If the system name doesn't arrive for a " +
					"running thread then it was deleted so stop the thread. The Observed systms are {}", 
					storage.getObservedSystems().values().stream().map(Systm::toString).collect(Collectors.joining(", ")));
			
			// 2.4. start a new thread
			systmsToBeObserved.stream().forEach(s -> {
				// add to the storage
				storage.addToObservedSystems(s);
				// start the thread to observe the log file
				LogReader logReader = (LogReader) context.getBean("logReader", s);
				new Thread(logReader).start();
			});
			
			
			// 3. waiting for 1 mins
			// TODO make it configurable
			LOGGER.debug("I'll wait for 1 mins");
			Thread.sleep(1 * 60 * 1000);
		}
	}
	

	public Storage getStorage() {
		return storage;
	}

	public void setStorage(Storage storage) {
		this.storage = storage;
	}

	public RestClient getRestClient() {
		return restClient;
	}

	public void setRestClient(RestClient restClient) {
		this.restClient = restClient;
	}


}
