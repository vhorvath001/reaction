package org.reaction.worker;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.reaction.worker.call.RestClient;
import org.reaction.worker.call.RetryRestClient;
import org.reaction.worker.execution.OSCommanExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;


public class ExecutorWorker {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(ExecutorWorker.class);
	
	@Autowired
	private ApplicationContext applicationContext;
	
	private OSCommanExecutor osCommandExecutor = null;
	private RestClient restClient = null;
	private RetryRestClient retryRestClient = null;
	private volatile boolean shouldRun = true;
	private ExecutorService threadPool = null;

	@Value("${application.executor.sleeping}")
	private int sleeping;
	@Value("${application.executor.max_nr_running_commands}")
	private int maxNrRunningCommands;
	
	
	public void start() throws InterruptedException {
		threadPool = Executors.newFixedThreadPool(maxNrRunningCommands);
		((ExecutorWorker)applicationContext.getBean("executor")).loop();
	}

	
	void loop() throws InterruptedException {
		LOGGER.info("The Executor worker thread has been started.");
		LocalDateTime prevLoop = LocalDateTime.of(1984, 12, 16, 7, 45, 55);
		while (shouldRun) {
			if (prevLoop.until( LocalDateTime.now(), ChronoUnit.SECONDS) > sleeping) {
				// executing the commands coming from the server
				execute();
				// waiting for some sec, configured in the prop file
				LOGGER.debug("I'll wait for "+sleeping+" sec...");
				prevLoop = LocalDateTime.now();
			}
			Thread.sleep(500);
		}
		shutdownThreadPool();
		retryRestClient.stop();
	}


	void execute() throws InterruptedException {
		// getting the commands to be executed for this host
		List<Map<String,String>> commands = getCommands();
		
		// executing the commands parallel
		commands.stream().forEach(c -> {
			threadPool.submit(() -> {
				// 2.1 calling the OS command
				String eventLifeId = c.get("eventLifeId");
				Map<String,Object> result = null;
				try {
					result = osCommandExecutor.execute(c.get("command"), c.get("osUser"), c.get("outputPattern"));
				}
				catch (Throwable t) {
					LOGGER.error("Error occurred!", t);
					// sending back the error message
					retryRestClient.sendResult(eventLifeId, false, t.getMessage(), null);
				}
				if (result != null) {
					// sending back the result
					retryRestClient.sendResult(eventLifeId, 
				   			                   (Boolean)result.get("successful"),
				   			                   (String)result.get("output"),
				   			                   (String)result.get("extractedValue"));
				}
			});
		});

	}

	
	private void shutdownThreadPool() {
		try {
		    threadPool.shutdown();
		    threadPool.awaitTermination(10, TimeUnit.SECONDS);
		}
		catch (InterruptedException e) {
			LOGGER.error("Tasks interrupted.", e);
		}
		finally {
		    if (!threadPool.isTerminated()) {
		        System.err.println("cancel non-finished tasks");
		        LOGGER.error("Cancel non-finished tasks.");
		    }
		    threadPool.shutdownNow();
		}		
	}
	

	private List<Map<String, String>> getCommands() {
		return restClient.getCommands();
	}

	
	public void stop() {
		this.shouldRun = false;
	}

	public OSCommanExecutor getOsCommandExecutor() {
		return osCommandExecutor;
	}

	public void setOsCommandExecutor(OSCommanExecutor osCommandExecutor) {
		this.osCommandExecutor = osCommandExecutor;
	}

	public RestClient getRestClient() {
		return restClient;
	}

	public void setRestClient(RestClient restClient) {
		this.restClient = restClient;
	}

	public void setRetryRestClient(RetryRestClient retryRestClient) {
		this.retryRestClient = retryRestClient;
	}

	public void setThreadPool(ExecutorService threadPool) {
		this.threadPool = threadPool;
	}

}
