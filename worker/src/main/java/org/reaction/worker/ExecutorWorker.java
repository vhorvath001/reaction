package org.reaction.worker;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.reaction.common.contants.Constants;
import org.reaction.worker.call.RestClient;
import org.reaction.worker.execution.OSCommanExecutor;
import org.reaction.worker.log.LogReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;


public class ExecutorWorker {

	
	private static ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext(Constants.APPLICATION_CONTEXT_PATH);
	private static final Logger LOGGER = LoggerFactory.getLogger(LogReader.class);
	
	private OSCommanExecutor osCommandExecutor = null;
	private RestClient restClient = null;

	@Value("${application.executor.sleeping}")
	private int sleeping;

	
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
			List<Map<String,String>> commands = getCommands();
			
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

			// 3. waiting for some sec, configured in the prop file
			LOGGER.debug("I'll wait for "+sleeping+" sec...");
			Thread.sleep(sleeping * 1000);
			
		}
	}
	

	private List<Map<String, String>> getCommands() {
		try {
			return restClient.getCommands();
		} catch(ResourceAccessException|HttpClientErrorException|HttpServerErrorException e) {
			LOGGER.error("Warning! The server cannot be called!", e);
			return new ArrayList<>();
		} catch(Exception e) {
			LOGGER.error("Unknown error!", e);
			return new ArrayList<>();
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
