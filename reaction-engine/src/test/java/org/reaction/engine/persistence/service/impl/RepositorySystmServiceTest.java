package org.reaction.engine.persistence.service.impl;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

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
//@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations="classpath:applicationContext-test.xml")
public class RepositorySystmServiceTest {

	private RepositorySystmService instance;
	
	@Autowired
	private ApplicationContext applicationContext;
	@MockBean
	private SystmEntityRepository mockedSystmEntityRepository;
	
	
	@Before
	public void setUp() {
		instance = applicationContext.getBean(RepositorySystmService.class);
	}
	
	
	@Test
	public void testGetSystmByHost() {
		String host = "localhost";

		List<SystmEntity> systmEntities = Collections.singletonList(SystmEntity.builder().id(0l)
																						 .name("localhost wildfly")
																						 .host(host)
																						 .type(SystemTypeEnum.APPLICATION)
																						 .logLevel(LogLevelEnum.ERROR).build());
		// creating the expectations in mocks
		//    for mockedSystmEntityRepository
		when(mockedSystmEntityRepository.findActivatedByHost(host)).thenReturn(systmEntities );
		List<SystmEntity> childreSystmEntities = Collections.singletonList(SystmEntity.builder().id(1l)
				 																				.name("server log")
				 																				.parent(systmEntities.get(0))
				 																				.logPath("/local/vikhor/container/nevisidm/wildfly-8.2.1.Final/standalone/log/server.log")
				 																				.logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])")
				 																				.type(SystemTypeEnum.LOG_FILE).build());
		when(mockedSystmEntityRepository.findByParent(any())).thenReturn(childreSystmEntities);

		// call the method to be tested
		List<Systm> systms = instance.getSystmByHost(host );

		// check & verify
		assertEquals(1, systms.size());
		assertEquals(host, systms.get(0).getHost());
		assertEquals(SystemTypeEnum.LOG_FILE, systms.get(0).getType());
		assertEquals(LogLevelEnum.ERROR, systms.get(0).getLogLevel());
		assertEquals(0l, systms.get(0).getParent().getId().longValue());
		assertEquals("/local/vikhor/container/nevisidm/wildfly-8.2.1.Final/standalone/log/server.log", systms.get(0).getLogPath());
		assertEquals("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])", systms.get(0).getLogHeaderPattern());
	}
	
}