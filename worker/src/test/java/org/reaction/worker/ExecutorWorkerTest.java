package org.reaction.worker;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.reaction.worker.call.RestClient;
import org.reaction.worker.execution.OSCommanExecutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations="classpath:applicationContext-test.xml")
public class ExecutorWorkerTest {

	
	@Autowired
	private ApplicationContext applicationContext;

	private ExecutorWorker instance;
	
	@Autowired
	@Qualifier("mockedOSCommanExecutor")
	private OSCommanExecutor mockedOSCommanExecutor;
	
	@Autowired
	@Qualifier("mockedRestClient")
	private RestClient mockedRestClient;

	
	@Before
	public void setUp() {
		instance = (ExecutorWorker)applicationContext.getBean("executor");
	}
	
	
	@Test
	public void testExecute_successful() throws InterruptedException, IOException {
		String eventLifeId = "11";
		String commandText = "ls -l";
		String outputPattern = ".* [a-zA-Z0-9]* (?<VALUE_TO_BE_EXTRACTED>[0-9*]) - [a-zA-Z0-9]* .*";
		
		// creating the expectations in mocks
		//    for mockedRestClient
		List<Map<String, String>> commands = new ArrayList<>();
		Map<String, String> command = new HashMap<>();
		command.put("eventLifeId", eventLifeId);
		command.put("command", commandText);
		command.put("outputPattern", outputPattern);
		commands.add(command);		
		Mockito.when(mockedRestClient.getCommands()).thenReturn(commands);
		//    for mockedOSCommanExecutor
		Mockito.doNothing().when(mockedOSCommanExecutor).execute(commandText, eventLifeId);
		Mockito.when(mockedOSCommanExecutor.isSuccessful()).thenReturn(true);
		Mockito.when(mockedOSCommanExecutor.getOutput()).thenReturn("output");

		// calling the method to be tested
		instance.execute();
		
		// checking & verifying
		Mockito.verify(mockedRestClient, Mockito.times(1)).getCommands();
		Mockito.verify(mockedRestClient, Mockito.times(1)).sendResult(eventLifeId, true, "output");
		Mockito.verify(mockedOSCommanExecutor, Mockito.times(1)).execute(commandText, outputPattern);
		Mockito.verify(mockedOSCommanExecutor, Mockito.times(1)).isSuccessful();
		Mockito.verify(mockedOSCommanExecutor, Mockito.times(1)).getOutput();
		Mockito.verifyNoMoreInteractions(mockedOSCommanExecutor, mockedRestClient);
	}
	
	
	@After
	public void clearMocks() {
		Mockito.reset(mockedRestClient);
		Mockito.reset(mockedOSCommanExecutor);
	}
	
}