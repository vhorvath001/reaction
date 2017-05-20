package org.reaction.engine.persistence.service.impl;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.contants.SystemTypeEnum;
import org.reaction.common.domain.Systm;
import org.reaction.engine.persistence.model.SystmEntity;
import org.reaction.engine.persistence.repository.SystmEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@ContextConfiguration(locations="classpath:applicationContext-test.xml")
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
	
	
	@Before
	public void setUp() {
		instance = applicationContext.getBean(RepositorySystmService.class);
		builSystemHier();
	}
	
	
	@Test
	public void testGetSystmByHost_successful_group() {
		String host = "ormlprap60";
		
		// creating the expectations in mocks
		//    for mockedSystmEntityRepository
		when(mockedSystmEntityRepository.findActivatedByHost(host)).thenReturn( Collections.singletonList(soaServersSystem) );
		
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
		assertEquals("{ \"Sun\": [\"00:00-24:00\"] }", systms.get(0).getMaintenanceWindow().getMaintenanceWindowText());
		assertEquals("{ \"Sun\": [\"00:00-24:00\"] }", systms.get(1).getMaintenanceWindow().getMaintenanceWindowText());
		
		verify(mockedSystmEntityRepository, times(1)).findActivatedByHost(host);
		verify(mockedSystmEntityRepository, times(1)).findByParent(any());
		verifyNoMoreInteractions(mockedSystmEntityRepository);
	}
	
	
	@Test
	public void testGetSystmByHost_successful_log() {
		String host = "ormlprap60";
		
		// creating the expectations in mocks
		//    for mockedSystmEntityRepository
		when(mockedSystmEntityRepository.findActivatedByHost(host)).thenReturn( Collections.singletonList(soaServer1System) );
		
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

		verify(mockedSystmEntityRepository, times(1)).findActivatedByHost(host);
		verifyNoMoreInteractions(mockedSystmEntityRepository);
	}
	
	
	private SystmEntity builSystemHier() {
		meliusSystem = SystmEntity.builder().id(0l)
											.name("Melius")
											.logLevel(LogLevelEnum.ERROR)
											.type(SystemTypeEnum.APPLICATION).build();
		soaServersSystem = SystmEntity.builder().id(1l)
												.name("SOA servers")
												.type(SystemTypeEnum.GROUP)
												.host("ormlprap60")
												.logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])")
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
}