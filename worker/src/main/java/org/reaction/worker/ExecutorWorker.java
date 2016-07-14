package org.reaction.worker;

import java.util.List;
import java.util.Map;

import org.reaction.common.contants.Constants;
import org.reaction.worker.call.RestClient;
import org.reaction.worker.execution.OSCommanExecutor;
import org.reaction.worker.log.LogReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ClassPathXmlApplicationContext;


public class ExecutorWorker {

	
	private static ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext(Constants.APPLICATION_CONTEXT_PATH);
	private static final Logger LOGGER = LoggerFactory.getLogger(LogReader.class);
	
	private OSCommanExecutor osCommandExecutor = null;
	private RestClient restClient = null;

	
	public static void main(String[] args) throws InterruptedException {
		ExecutorWorker executor = (ExecutorWorker) context.getBean("executor");
		try {
			executor.doWhatYouHaveToDo();
		} finally {
			context.close();
		}
	}


	private void doWhatYouHaveToDo() throws InterruptedException {
		LOGGER.info("The Executor worker thread has been started.");
		while (true) {
			// 1. getting the commands to be executed for this host
			List<Map<String,String>> commands = restClient.getCommands();
			
			// 2. executing the commands one by one
			// TODO the commands belong to different workflows => they can be executed parallel
			commands.stream().forEach(c -> {
				// 2.1 calling the OS command
				String eventLifeId = c.get("eventLifeId");
				String command = c.get("command");
				try {
					osCommandExecutor.execute(command);
					// sending back the result
					restClient.sendResult(eventLifeId, osCommandExecutor.isSuccessful(), osCommandExecutor.getOutput());
				}
				catch (Throwable t) {
					// sending back the error message
					restClient.sendResult(eventLifeId, false, t.getMessage());
				}
			});

			// 3. waiting for 1 mins
			// TODO make it configurable
			LOGGER.debug("I'll wait for 1 mins");
			Thread.sleep(1 * 60 * 1000);
		}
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


}
