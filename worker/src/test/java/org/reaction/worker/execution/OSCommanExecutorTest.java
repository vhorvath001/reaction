package org.reaction.worker.execution;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations="classpath:applicationContext-test.xml")
public class OSCommanExecutorTest {

	
	@Autowired
	private ApplicationContext applicationContext;

	private OSCommanExecutor instance;
	private String os;
	
	@Autowired
	@Qualifier("mockedRuntime")
	private Runtime mockedRuntime;
	
	@Autowired
	@Qualifier("mockedProcess")
	private Process mockedProcess;
	

	@Before
	public void setUp() {
		instance = (OSCommanExecutor)applicationContext.getBean("osCommandExecutor");
		// store and set the os.name System prop
		os = System.getProperty("os.name");
		System.setProperty("os.name", " nix ");
	}
	
	
	@Test
	public void testExecute_successful() throws IOException, InterruptedException {
		String commandText = "ls -l";
		String outputPattern = ".* [a-zA-Z0-9]* - (?<VALUETOBEEXTRACTED>[ A-Z]*) - [a-zA-Z0-9]* .*";
		String executeOSCommand = "/bin/sh";
		String output = "almafa asGF54Gdfh4g - ITISWHAT I NEED - Sgnkgj98DFG8zhHhf sfdsd++";
		
		// creating the expectations in mocks
		//    for mockedRuntime
		Mockito.when(mockedProcess.waitFor()).thenReturn(0);
		Mockito.when(mockedProcess.exitValue()).thenReturn(0);
		Mockito.when(mockedProcess.getInputStream()).thenReturn(new ByteArrayInputStream(output.getBytes("UTF-8")));
		Mockito.when(mockedProcess.getErrorStream()).thenReturn(new ByteArrayInputStream("".getBytes("UTF-8")));
		String[] cmd = new String[]{executeOSCommand , commandText};
		String[] env = {"PATH=/bin:/usr/bin/"};
		Mockito.when(mockedRuntime.exec(cmd, env)).thenReturn(mockedProcess);
		
		// calling the method to be tested
		instance.execute(commandText, outputPattern);

		// checking & verifying
		Mockito.verify(mockedRuntime, Mockito.times(1)).exec(cmd, env);
		Mockito.verify(mockedProcess, Mockito.times(1)).waitFor();
		Mockito.verify(mockedProcess, Mockito.times(1)).exitValue();
		Mockito.verify(mockedProcess, Mockito.times(1)).getInputStream();
		Mockito.verify(mockedProcess, Mockito.times(1)).getErrorStream();

		assertEquals("ITISWHAT I NEED", instance.getOutput());
		assertTrue(instance.isSuccessful());
		Mockito.verifyNoMoreInteractions(mockedRuntime, mockedProcess);
	}
	
	
	@Test
	public void testExecute_successful_emptyOutputPattern() throws IOException, InterruptedException {
		String commandText = "ls -l";
		String outputPattern = null;
		String executeOSCommand = "/bin/sh";
		String output = "almafa asGF54Gdfh4g - ITISWHAT I NEED - Sgnkgj98DFG8zhHhf sfdsd++";
		
		// creating the expectations in mocks
		//    for mockedRuntime
		Mockito.when(mockedProcess.waitFor()).thenReturn(0);
		Mockito.when(mockedProcess.exitValue()).thenReturn(0);
		Mockito.when(mockedProcess.getInputStream()).thenReturn(new ByteArrayInputStream(output.getBytes("UTF-8")));
		Mockito.when(mockedProcess.getErrorStream()).thenReturn(new ByteArrayInputStream("".getBytes("UTF-8")));
		String[] cmd = new String[]{executeOSCommand , commandText};
		String[] env = {"PATH=/bin:/usr/bin/"};
		Mockito.when(mockedRuntime.exec(cmd, env)).thenReturn(mockedProcess);
		
		// calling the method to be tested
		instance.execute(commandText, outputPattern);
		
		// checking & verifying
		Mockito.verify(mockedRuntime, Mockito.times(1)).exec(cmd, env);
		Mockito.verify(mockedProcess, Mockito.times(1)).waitFor();
		Mockito.verify(mockedProcess, Mockito.times(1)).exitValue();
		Mockito.verify(mockedProcess, Mockito.times(1)).getInputStream();
		Mockito.verify(mockedProcess, Mockito.times(1)).getErrorStream();

		assertEquals("almafa asGF54Gdfh4g - ITISWHAT I NEED - Sgnkgj98DFG8zhHhf sfdsd++", instance.getOutput());
		assertTrue(instance.isSuccessful());
		Mockito.verifyNoMoreInteractions(mockedRuntime, mockedProcess);
	}

	
	@Test
	public void testExecute_unsuccessful() throws IOException, InterruptedException {
		String commandText = "ls -l";
		String outputPattern = null;
		String executeOSCommand = "/bin/sh";
		String error = "Error occurred! blahblah";
		
		// creating the expectations in mocks
		//    for mockedRuntime
		Mockito.when(mockedProcess.waitFor()).thenReturn(1);
		Mockito.when(mockedProcess.exitValue()).thenReturn(0);
		Mockito.when(mockedProcess.getInputStream()).thenReturn(new ByteArrayInputStream("".getBytes("UTF-8")));
		Mockito.when(mockedProcess.getErrorStream()).thenReturn(new ByteArrayInputStream(error.getBytes("UTF-8")));
		String[] cmd = new String[]{executeOSCommand , commandText};
		String[] env = {"PATH=/bin:/usr/bin/"};
		Mockito.when(mockedRuntime.exec(cmd, env)).thenReturn(mockedProcess);
		
		// calling the method to be tested
		instance.execute(commandText, outputPattern);

		// checking & verifying
		Mockito.verify(mockedRuntime, Mockito.times(1)).exec(cmd, env);
		Mockito.verify(mockedProcess, Mockito.times(1)).waitFor();
		Mockito.verify(mockedProcess, Mockito.times(1)).getInputStream();
		Mockito.verify(mockedProcess, Mockito.times(1)).getErrorStream();
		
		assertEquals(error, instance.getOutput());
		assertFalse(instance.isSuccessful());
		Mockito.verifyNoMoreInteractions(mockedRuntime, mockedProcess);
	}

	
	@After
	public void cleanUp() {
		System.setProperty("os.name", os);
		Mockito.reset(mockedRuntime);
		Mockito.reset(mockedProcess);
	}

}
