package org.reaction.worker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.domain.Systm;
import org.reaction.worker.call.RestClient;
import org.reaction.worker.log.LogReader;
import org.reaction.worker.storage.Storage;
import org.reaction.worker.thread.ThreadManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;


@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations="classpath:applicationContext-test.xml")
public class ReaderWorkerTest {

	
	private ReaderWorker instance;
	
	@Autowired
	private ApplicationContext applicationContext;

	@Autowired
	@Qualifier("mockedRestClient")
	private RestClient mockedRestClient;
	
	@Autowired
	@Qualifier("logReader")
	private LogReader mockedLogReader;

	@Autowired
	@Qualifier("mockedThreadManager")
	private ThreadManager mockedThreadManager;

	@Autowired
	@Qualifier("storage")
	private Storage storage;

	
	@Before
	public void setUp() {
		instance = (ReaderWorker) applicationContext.getBean("reader");
	}
	
	
	// the worker has just started and first refreshing its cache with 2 systems
	@Test
	public void testRefresh_succesful_firstInitialization() throws InterruptedException {
		// creating the expectations in mocks
		//    for mockedRestClient
		List<Systm> systms = new ArrayList<>();
		systms.add(Systm.builder().logPath("/home/vikhor/work/reaction/src/git/reaction/management_app/reaction_debug.log")
                                  .host("Acme")
				                  .logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [[~LOGLEVEL]] [~COMPONENT]:")
				                  .logLevel(LogLevelEnum.ERROR)
				                  .id(0l).build());
		systms.add(Systm.builder().logPath("/local/weblogic/domain/server1/log/soa1.log")
                                  .host("Acme2")
                                  .logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] - [~LOGLEVEL] - [~COMPONENT]:")
                                  .logLevel(LogLevelEnum.ERROR)
                                  .id(1l).build());
		Mockito.when(mockedRestClient.getSystms()).thenReturn(systms);
		//    for mockedLogReader
		Mockito.when(mockedLogReader.setSystm(systms.get(0))).thenReturn(mockedLogReader);
		Mockito.when(mockedLogReader.setSystm(systms.get(1))).thenReturn(mockedLogReader);
		//    for mockedThreadManager
		Mockito.doNothing().when(mockedThreadManager).startNewThread(mockedLogReader);
		Mockito.doNothing().when(mockedThreadManager).startNewThread(mockedLogReader);
		
		// calling the method to be tested
		instance.refresh();
		
		// checking & verifying
		Mockito.verify(mockedRestClient, Mockito.times(1)).getSystms();
		Mockito.verify(mockedLogReader, Mockito.times(2)).setSystm( Mockito.any(Systm.class) );
		Mockito.verify(mockedThreadManager, Mockito.times(2)).startNewThread( Mockito.any(Thread.class) );
		assertEquals(systms.get(0).getLogPath(), storage.getObservedSystems().get(0l).getLogPath());
		assertEquals(systms.get(1).getLogPath(), storage.getObservedSystems().get(1l).getLogPath());
		Mockito.verifyNoMoreInteractions(mockedLogReader, mockedRestClient, mockedThreadManager);
	}
	
	
	// 1. the worker contains 3 systms
	// 2. 3 systms arrive from the server (one new one and one changed one that exists already and one unchanged that exists)
	// activity: one existing systm (that the worker had already) has to be replaced, one new systm has to be observed and the other existing systm (that the worker had already) has to be removed
	@Test
	public void testRefresh_succesful_oneChangedOneRemoved() throws InterruptedException {
		// ********************************* initializing the ReaderWorker with 2 systems ************************************
		// creating the expectations in mocks
		//    for mockedRestClient
		List<Systm> systms = new ArrayList<>();
		systms.add(Systm.builder().logPath("/home/vikhor/work/reaction/src/git/reaction/management_app/reaction_debug.log")
                                  .host("Acme")
				                  .logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [[~LOGLEVEL]] [~COMPONENT]:")
				                  .logLevel(LogLevelEnum.ERROR)
				                  .id(0l).build());
		systms.add(Systm.builder().logPath("/local/weblogic/domain/server1/log/soa1.log")
                                  .host("Acme")
                                  .logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] - [~LOGLEVEL] - [~COMPONENT]:")
                                  .logLevel(LogLevelEnum.ERROR)
                                  .id(1l).build());
		systms.add(Systm.builder().logPath("/local/weblogic/domain/server1/log/soa2.log")
                                  .host("Acme")
                                  .logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] - [~LOGLEVEL] - [~COMPONENT]:")
                                  .logLevel(LogLevelEnum.ERROR)
                                  .id(2l).build());
		Mockito.when(mockedRestClient.getSystms()).thenReturn(systms);
		//    for mockedLogReader
		Mockito.when(mockedLogReader.setSystm(systms.get(0))).thenReturn(mockedLogReader);
		Mockito.when(mockedLogReader.setSystm(systms.get(1))).thenReturn(mockedLogReader);
		Mockito.when(mockedLogReader.setSystm(systms.get(2))).thenReturn(mockedLogReader);
		//    for mockedThreadManager
		Mockito.doNothing().when(mockedThreadManager).startNewThread(mockedLogReader);
		Mockito.doNothing().when(mockedThreadManager).startNewThread(mockedLogReader);
		Mockito.doNothing().when(mockedThreadManager).startNewThread(mockedLogReader);
		
		// calling the method to be tested
		instance.refresh();
		
		// ********************************* 3 new system arrive (one new one and one changed one that exists already and one unchanged that exists) ************************************
		// activity: one existing systm (that the worker had already) has to be replaced, one new systm has to be observed and the other existing systm (that the worker had already) has to be removed
		//   id:  first ->   0  second refresh call  ->                        and in the end =>    2  
		//                   1                           1  (changed)                               3
		//                   2                           2  (not changed)                           1
		//                                               3  (new)
		// creating the expectations in mocks
		//    for mockedRestClient
		systms = new ArrayList<>();
		// new system
		systms.add(Systm.builder().logPath("/websphere/log/server.log")
                                  .host("Acme")
				                  .logHeaderPattern("([~LOGLEVEL]) -- [~DATE:yyyy-MM-dd HH:mm:ss,SSS] - [~COMPONENT]:")
				                  .logLevel(LogLevelEnum.ERROR)
				                  .id(3l).build());
		// existing system (logpath changed)
		systms.add(Systm.builder().logPath("/local/weblogic/domain/server1/log/soa_1.log")
                                  .host("Acme")
                                  .logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] - [~LOGLEVEL] - [~COMPONENT]:")
                                  .logLevel(LogLevelEnum.ERROR)
                                  .id(1l).build());
		// existing system (not changed)
		systms.add(Systm.builder().logPath("/local/weblogic/domain/server1/log/soa2.log")
                                  .host("Acme")
                                  .logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] - [~LOGLEVEL] - [~COMPONENT]:")
                                  .logLevel(LogLevelEnum.ERROR)
                                  .id(2l).build());
		Mockito.when(mockedRestClient.getSystms()).thenReturn(systms);
		//    for mockedLogReader
		Mockito.when(mockedLogReader.setSystm(systms.get(0))).thenReturn(mockedLogReader);
		Mockito.when(mockedLogReader.setSystm(systms.get(1))).thenReturn(mockedLogReader);
		Mockito.when(mockedLogReader.setSystm(systms.get(2))).thenReturn(mockedLogReader);
		Mockito.doNothing().when(mockedLogReader).stop();
		Mockito.doNothing().when(mockedLogReader).stop();
		//    for mockedThreadManager
		Mockito.doNothing().when(mockedThreadManager).startNewThread(mockedLogReader);
		Mockito.doNothing().when(mockedThreadManager).startNewThread(mockedLogReader);
		
		// calling the method to be tested
		instance.refresh();
		
		// checking & verifying
		Mockito.verify(mockedRestClient, Mockito.times(2)).getSystms();
		Mockito.verify(mockedLogReader, Mockito.times(5)).setSystm( Mockito.any(Systm.class) );
		Mockito.verify(mockedLogReader, Mockito.times(2)).stop();
		Mockito.verify(mockedThreadManager, Mockito.times(5)).startNewThread( Mockito.any(Thread.class) );
		assertEquals(3, storage.getObservedSystems().size());
		// the new system is inserted
		assertEquals("/websphere/log/server.log", storage.getObservedSystems().get(3l).getLogPath());
		// the existing is changed
		assertEquals("/local/weblogic/domain/server1/log/soa_1.log", storage.getObservedSystems().get(1l).getLogPath());
		// the existing is unchanged
		assertEquals("/local/weblogic/domain/server1/log/soa2.log", storage.getObservedSystems().get(2l).getLogPath());
		// the old one is removed
		assertNull(storage.getObservedSystems().get(0l));
		Mockito.verifyNoMoreInteractions(mockedLogReader, mockedRestClient, mockedThreadManager);
	}
	
	
	@After
	public void clearMocks() {
		Mockito.reset(mockedRestClient);
		Mockito.reset(mockedLogReader);
		Mockito.reset(mockedThreadManager);
		// clean Storage
		storage.setObservedSystems(new HashMap<Long, Systm>());
		storage.setLogReaders(new HashMap<Long, LogReader>());
	}
	
}
