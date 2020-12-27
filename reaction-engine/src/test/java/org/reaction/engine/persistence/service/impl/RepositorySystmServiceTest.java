package org.reaction.engine.persistence.service.impl;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatcher;
import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.contants.SystemTypeEnum;
import org.reaction.common.domain.InputSourceType;
import org.reaction.common.domain.Systm;
import org.reaction.engine.persistence.model.InputSourceTypeEntity;
import org.reaction.engine.persistence.model.SystmEntity;
import org.reaction.engine.persistence.repository.SystmEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.argThat;
import static org.mockito.Mockito.*;

@RunWith(SpringRunner.class)
@ContextConfiguration(locations="classpath:applicationContext-unit-test.xml")
public class RepositorySystmServiceTest {

	private RepositorySystmService instance;
	
	@Autowired
	private ApplicationContext applicationContext;
	@MockBean
	private SystmEntityRepository mockedSystmEntityRepository;
	
	private SystmEntity meliusSystem;
	private SystmEntity soaServersSystem;
	private SystmEntity soaServer1System;
	private SystmEntity soaServer2System;
	private InputSourceTypeEntity reactionInputSourceTypeEntity = InputSourceTypeEntity.builder().id(0l)
                                                                                         .code("REACTION-WORKER").build();
	private InputSourceTypeEntity splunkInputSourceTypeEntity = InputSourceTypeEntity.builder().id(1l)
			                                                                                   .code("splunk8").build();
	private InputSourceType splunkInputSourceType = InputSourceType.builder().id(1l)
																			 .code("splunk8").build();


	@Before
	public void setUp() {
		instance = applicationContext.getBean(RepositorySystmService.class);
	}
	
	
	@Test
	public void testGetSystmByHost_successful_group1() {
		String host = "ADNLT653";
		builSystemHier1();
		
		// creating the expectations in mocks
		//    for mockedSystmEntityRepository
		when(mockedSystmEntityRepository.findByHost(host)).thenReturn( Collections.singletonList(soaServersSystem) );
		
		List<SystmEntity> children = new ArrayList<>();
		children.add(soaServer1System);
		children.add(soaServer2System);
		when(mockedSystmEntityRepository.findByParent( any() )).thenReturn(children);
		
		// call the method to be tested
		List<Systm> systms = instance.getSystmByHost(host );
		
		// check & verify
		assertEquals(2, systms.size());
		assertEquals(host, systms.get(0).getHost());
		assertEquals(host, systms.get(1).getHost());
		assertEquals(SystemTypeEnum.LOG_FILE, systms.get(0).getType());
		assertEquals(SystemTypeEnum.LOG_FILE, systms.get(1).getType());
		assertEquals(LogLevelEnum.ERROR, systms.get(0).getLogLevel());
		assertEquals(LogLevelEnum.ERROR, systms.get(1).getLogLevel());
		assertEquals("/usr/weblogic/soa_server1/logs/soa1.log", systms.get(0).getLogPath());
		assertEquals("/usr/weblogic/soa_server1/logs/soa2.log", systms.get(1).getLogPath());
		assertEquals("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])", systms.get(0).getLogHeaderPattern());
		assertEquals("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])", systms.get(1).getLogHeaderPattern());
		assertTrue(systms.get(0).getLogHeaderPatternEnabled());
		assertTrue(systms.get(1).getLogHeaderPatternEnabled());
		assertEquals("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])", systms.get(1).getLogHeaderPattern());
		
		assertEquals("{ \"Sun\": [\"00:00-24:00\"] }", systms.get(0).getMaintenanceWindow().getMaintenanceWindowText());
		assertEquals("{ \"Sun\": [\"00:00-24:00\"] }", systms.get(1).getMaintenanceWindow().getMaintenanceWindowText());
		
		verify(mockedSystmEntityRepository, times(1)).findByHost(host);
		verify(mockedSystmEntityRepository, times(1)).findByParent(any());
		verifyNoMoreInteractions(mockedSystmEntityRepository);
	}
	
	
	@Test
	public void testGetSystmByHost_successful_group2() {
		String host = "ADNLT653";
		builSystemHier2();
		
		// creating the expectations in mocks
		//    for mockedSystmEntityRepository
		when(mockedSystmEntityRepository.findByHost(host)).thenReturn( Collections.singletonList(soaServersSystem) );
		
		List<SystmEntity> children = new ArrayList<>();
		children.add(soaServer1System);
		children.add(soaServer2System);
		when(mockedSystmEntityRepository.findByParent( any() )).thenReturn(children);
		
		// call the method to be tested
		List<Systm> systms = instance.getSystmByHost(host );
		
		// check & verify
		assertEquals(2, systms.size());
		assertEquals("ADNLT653", systms.get(0).getHost());
		assertEquals("ADNLT654", systms.get(1).getHost());
		assertEquals(SystemTypeEnum.LOG_FILE, systms.get(0).getType());
		assertEquals(SystemTypeEnum.LOG_FILE, systms.get(1).getType());
		assertEquals(LogLevelEnum.ERROR, systms.get(0).getLogLevel());
		assertEquals(LogLevelEnum.ERROR, systms.get(1).getLogLevel());
		assertEquals("/usr/weblogic/soa_server/logs/soa.log", systms.get(0).getLogPath());
		assertEquals("/usr/weblogic/soa_server/logs/soa.log", systms.get(1).getLogPath());
		assertEquals("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])", systms.get(0).getLogHeaderPattern());
		assertTrue(systms.get(0).getLogHeaderPatternEnabled());
		assertFalse(systms.get(1).getLogHeaderPatternEnabled());
		assertEquals("{ \"Sun\": [\"00:00-24:00\"] }", systms.get(0).getMaintenanceWindow().getMaintenanceWindowText());
		assertEquals("{ \"Sun\": [\"00:00-24:00\"] }", systms.get(1).getMaintenanceWindow().getMaintenanceWindowText());
		
		verify(mockedSystmEntityRepository, times(1)).findByHost(host);
		verify(mockedSystmEntityRepository, times(1)).findByParent(any());
		verifyNoMoreInteractions(mockedSystmEntityRepository);
	}

	
	@Test
	public void testGetSystmByHost_successful_log() {
		String host = "ADNLT653";
		builSystemHier1();
		
		// creating the expectations in mocks
		//    for mockedSystmEntityRepository
		when(mockedSystmEntityRepository.findByHost(host)).thenReturn( Collections.singletonList(soaServer1System) );
		
		// call the method to be tested
		List<Systm> systms = instance.getSystmByHost(host );
		
		// check & verify
		assertEquals(1, systms.size());
		assertEquals(host, systms.get(0).getHost());
		assertEquals(SystemTypeEnum.LOG_FILE, systms.get(0).getType());
		assertEquals(LogLevelEnum.ERROR, systms.get(0).getLogLevel());
		assertEquals("/usr/weblogic/soa_server1/logs/soa1.log", systms.get(0).getLogPath());
		assertEquals("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])", systms.get(0).getLogHeaderPattern());
		assertEquals("{ \"Sun\": [\"00:00-24:00\"] }", systms.get(0).getMaintenanceWindow().getMaintenanceWindowText());

		verify(mockedSystmEntityRepository, times(1)).findByHost(host);
		verifyNoMoreInteractions(mockedSystmEntityRepository);
	}


	@Test
	public void tgetSystmByInputSourceType_successful() {
		builSystemHier3();

		// creating the expectations in mocks
		//    for mockedSystmEntityRepository
		when(mockedSystmEntityRepository.findByInputSourceTypeEntity(splunkInputSourceTypeEntity)).thenReturn( Collections.singletonList(soaServersSystem) );
		when(mockedSystmEntityRepository.findByParent(argThat(new IsRequestWithId(soaServersSystem.getId())))).thenReturn(Arrays.asList(new SystmEntity[]{soaServer1System, soaServer2System}));
//				Mockito.when(client.get(Mockito.argThat(new IsRequestWithId(1)))).thenReturn("100");

		// call the method to be tested
		List<Systm> systms = instance.getSystmByInputSourceType(splunkInputSourceType);

		// check & verify
		assertEquals(1, systms.size());
		assertEquals(soaServer2System.getName(), systms.get(0).getName());
		assertEquals(soaServersSystem.getIdentifiers(), systms.get(0).getIdentifiers());
	}


	private SystmEntity builSystemHier1() {
		meliusSystem = SystmEntity.builder().id(0l)
											.name("Melius")
											.logLevel(LogLevelEnum.ERROR)
											.inputSourceTypeEntity(reactionInputSourceTypeEntity)
											.type(SystemTypeEnum.APPLICATION).build();
		soaServersSystem = SystmEntity.builder().id(1l)
												.name("SOA servers")
												.type(SystemTypeEnum.GROUP)
												.host("ADNLT653")
												.logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])")
												.logHeaderPatternEnabled(true)
												.maintenanceWindow("{ \"Sun\": [\"00:00-24:00\"] }")
												.parent(meliusSystem).build();
		soaServer1System = SystmEntity.builder().id(2l)
												.name("SOA server1")
												.type(SystemTypeEnum.LOG_FILE)
												.logPath("/usr/weblogic/soa_server1/logs/soa1.log")
												.parent(soaServersSystem).build();
		soaServer2System = SystmEntity.builder().id(3l)
												.name("SOA server2")
												.type(SystemTypeEnum.LOG_FILE)
												.logPath("/usr/weblogic/soa_server1/logs/soa2.log")
												.parent(soaServersSystem).build();
		return meliusSystem;
	}


	private SystmEntity builSystemHier2() {
		meliusSystem = SystmEntity.builder().id(0l)
											.name("Melius")
											.logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])")
											.logHeaderPatternEnabled(true)
											.maintenanceWindow("{ \"Sun\": [\"00:00-24:00\"] }")
											.logPath("/usr/weblogic/soa_server/logs/soa.log")
											.logLevel(LogLevelEnum.ERROR)
											.type(SystemTypeEnum.APPLICATION).build();
		soaServersSystem = SystmEntity.builder().id(1l)
												.name("SOA servers")
												.inputSourceTypeEntity(reactionInputSourceTypeEntity)
												.type(SystemTypeEnum.GROUP)
												.parent(meliusSystem).build();
		soaServer1System = SystmEntity.builder().id(2l)
												.name("SOA server1")
												.host("ADNLT653")
												.type(SystemTypeEnum.LOG_FILE)
												.parent(soaServersSystem).build();
		soaServer2System = SystmEntity.builder().id(3l)
												.name("SOA server2")
												.logHeaderPatternEnabled(false)
												.host("ADNLT654")
												.type(SystemTypeEnum.LOG_FILE)
												.parent(soaServersSystem).build();
		return meliusSystem;
	}

	private SystmEntity builSystemHier3() {
		meliusSystem = SystmEntity.builder().id(0l)
				.name("Melius")
				.maintenanceWindow("{ \"Sun\": [\"00:00-24:00\"] }")
				.type(SystemTypeEnum.APPLICATION).build();
		soaServersSystem = SystmEntity.builder().id(1l)
				.name("SOA servers")
				.inputSourceTypeEntity(splunkInputSourceTypeEntity)
				.identifiers("[{\"name\":\"host\",\"value\":\"localhost\"},{\"name\":\"source\",\"value\":\"/home/vikhor/work/reaction/src/reaction/management_app/reaction_debug.log\"}]")
				.type(SystemTypeEnum.GROUP)
				.parent(meliusSystem).build();
		soaServer1System = SystmEntity.builder().id(2l)
				.name("SOA server1")
				.inputSourceTypeEntity(reactionInputSourceTypeEntity)
				.type(SystemTypeEnum.LOG_FILE)
				.host("a")
				.logPath("b")
				.logHeaderPatternEnabled(false)
				.parent(soaServersSystem).build();
		soaServer2System = SystmEntity.builder().id(3l)
				.name("SOA server2")
				.type(SystemTypeEnum.LOG_FILE)
				.identifiers("[]")
				.parent(soaServersSystem).build();
		return meliusSystem;
	}

	class IsRequestWithId extends ArgumentMatcher<SystmEntity> {

		private final Long id;

		public IsRequestWithId(long id) {
			this.id = id;
		}

		@Override
		public boolean matches(Object arg) {
			SystmEntity systmEntity = (SystmEntity)arg;
			return id == systmEntity.getId();
		}
	}
}