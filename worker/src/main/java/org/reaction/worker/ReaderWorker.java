package org.reaction.worker;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.reaction.common.domain.Systm;
import org.reaction.worker.call.RestClient;
import org.reaction.worker.log.LogReader;
import org.reaction.worker.storage.Storage;
import org.reaction.worker.thread.ThreadManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;


public class ReaderWorker {

	
	@Autowired
	private ApplicationContext applicationContext;

	private static final Logger LOGGER = LoggerFactory.getLogger(ReaderWorker.class);

	private Storage storage = null;
	private RestClient restClient = null;
	private ThreadManager threadManager = null;
	
	@Value("${application.reader.sleeping}")
	private int sleeping;
	
	private volatile boolean shouldRun = true;
	
	
	public void start() throws InterruptedException {
		((ReaderWorker) applicationContext.getBean("reader")).loop();
	}
	
	
	void loop() throws InterruptedException {
		LOGGER.info("The Reader worker has been started.");
		LocalDateTime prevLoop = LocalDateTime.of(1984, 12, 16, 7, 45, 55);
		while (shouldRun) {
			if (prevLoop.until( LocalDateTime.now(), ChronoUnit.SECONDS) > sleeping) {
				// refreshing the system cache
				refresh();
				// waiting for some sec, configured in the prop file
				LOGGER.debug("I'll wait for " + sleeping + " sec...");
				prevLoop = LocalDateTime.now();
			}
			Thread.sleep(500);
		}
	}
	
	
	void refresh() {
		// getting the systm list from the server for the specific host asynchronously -> refreshing the cache
		// TODO call the engine with authentication
		LOGGER.info("I'll call the engine to get the systems.");
		List<Systm> systms = getSystm();
		LOGGER.info("The systems arrived from the server are\n{}", (systms == null ? "null" : systms.stream().map(Systm::toString).collect(Collectors.joining("\n"))));
		if (systms != null && systms.size() > 0) {
			// 2. start the Log Reader thread(s) -> only if it is new log file
			// 2.1. remove those systems that didn't change since the last refresh -> no need to stop their thread and start a new one
			List<Systm> systmsToBeObserved = systms.stream().filter(s ->  storage.getObservedSystem(s) == null || 
					                                                     !storage.getObservedSystem(s).getLogPath().equals(s.getLogPath()) ||
					                                                     !storage.getObservedSystem(s).getHost().equals(s.getHost()) ||
					                                                     !storage.getObservedSystem(s).getLogHeaderPattern().equals(s.getLogHeaderPattern()) ||
					                                                     !storage.getObservedSystem(s).getLogLevel().equals(s.getLogLevel()) )
															.collect(Collectors.toList());
			LOGGER.debug("I removed those systems from the list that didn't change since the last refresh ie. no need to stop their thread and start a new one. The remaining systems are\n{}", 
					systmsToBeObserved.stream().map(Systm::toString).collect(Collectors.joining("\n")));
			
			if (systmsToBeObserved.size() > 0) {
				// 2.2. if the system id matches but the other properties don't then there is an existing thread running -> stop it (i.e. remove it from observedSystems; see in LogReader)
				List<Systm> systmsToBeRemoved = systms.stream().filter(s -> storage.getObservedSystem(s) != null && 
									                                       (!storage.getObservedSystem(s).getLogPath().equals(s.getLogPath()) ||
								                                            !storage.getObservedSystem(s).getHost().equals(s.getHost()) ||
								                                            !storage.getObservedSystem(s).getLogHeaderPattern().equals(s.getLogHeaderPattern()) ||
								                                            !storage.getObservedSystem(s).getLogLevel().equals(s.getLogLevel()) ) )
						                                        .collect(Collectors.toList());
				systmsToBeRemoved.stream().forEach(s -> { storage.stopLogReader(s); 
				                                          storage.removeFromObservedSystems(s); });
				LOGGER.debug("If the system id matches but the other properties don't then there is an existing thread running -> stop it:\n{}", 
						systmsToBeRemoved.stream().map(Systm::toString).collect(Collectors.joining("\n")));
				
				// 2.3. if the system name doesn't arrive for a running thread then it was deleted so stop the thread
				Set<Long> systmIds = systms.stream().map(Systm::getId).collect(Collectors.toSet());
				systmsToBeRemoved = storage.getObservedSystems().values().stream().filter(os -> !systmIds.contains(os.getId()))
						                                                          .collect(Collectors.toList());
				systmsToBeRemoved.stream().forEach(s -> { storage.stopLogReader(s);
				                                          storage.removeFromObservedSystems(s); });
				LOGGER.debug("If the system id doesn't arrive for a running thread then it was deleted so stop the thread:\n{}", 
						systmsToBeRemoved.stream().map(Systm::toString).collect(Collectors.joining("\n")));
				
				// 2.4. start a new thread for each log file (systm)
				// TODO improving the thread management (thread pool?) to be able to stop the threads easily
				for(Systm s : systmsToBeObserved) {
					// add to the storage
					storage.addToObservedSystems(s);
					LogReader logReader = getLogReader().setSystm(s);
					storage.addToLogReaders(s, logReader);
					// start the thread to observe the log file
					threadManager.startNewThread(logReader);
				}
				LOGGER.info("The observed systms are \n{}", storage.getObservedSystems().values().stream().map(Systm::toString).collect(Collectors.joining("\n")));
			} else {
				LOGGER.info("No system was changed since the last refresh, no need to do anything...");
			}
			
		} else {
			LOGGER.info("No systm list got back from the server.");
		}
	}
	

	private List<Systm> getSystm() {
		try {
			return restClient.getSystms();
		} catch(ResourceAccessException|HttpClientErrorException|HttpServerErrorException e) {
			LOGGER.error("Warning! The server cannot be called!", e);
			return null;
		} catch(Exception e) {
			LOGGER.error("Unknown error!", e);
			return null;
		}
	}

	
	public void stop() {
		this.shouldRun = false;
	}
	

	public void setStorage(Storage storage) {
		this.storage = storage;
	}

	public void setRestClient(RestClient restClient) {
		this.restClient = restClient;
	}

	public LogReader getLogReader() {
		return (LogReader) applicationContext.getBean("logReader");
	}

	public void setThreadManager(ThreadManager threadManager) {
		this.threadManager = threadManager;
	}

}
