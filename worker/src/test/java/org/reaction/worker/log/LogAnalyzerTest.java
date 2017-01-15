package org.reaction.worker.log;

import static org.junit.Assert.*;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.reaction.common.domain.Systm;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(locations="classpath:applicationContext-test.xml")
public class LogAnalyzerTest {

	private LogAnalyzer instance;
	
	
	@Before
	public void setUp() {
		instance = new LogAnalyzer();
	}
	
	
	@Test
	public void testProcess_successful_notAll() {
		String line = "..* 2017-01-07 14:35:56,366 [DEBUG].*root: SystemList is called - admin_system.views";
		
		Systm systm = Systm.builder().logHeaderPattern("..* [~DATE:yyyy-MM-dd HH:mm:ss,SSS] [[~LOGLEVEL]].*[~COMPONENT]:").build();
		instance.setSystm(systm);
		
		boolean b = instance.process(line);
		
		assertTrue(b);
		assertEquals("2017-01-07 14:35:56,366", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss,SSS").format(instance.getDateTime()));
		assertEquals("DEBUG", instance.getLogLevel());
		assertEquals("root", instance.getComponent());
	}
	
	
	@Test
	public void testProcess_successful_all() {
		String line = "2017-01-07 14:35:56,366 *kutty kurutty* [DEBUG] {ORA-676784} [LogManager] - No more - root: SystemList is called - admin_system.views";
		
		Systm systm = Systm.builder().logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] *[~UNKNOWN]* [[~LOGLEVEL]] {[~ERRORCODE]} [[~CLASS]] - [~MESSAGE] - [~COMPONENT]:").build();
		instance.setSystm(systm);
		
		boolean b = instance.process(line);
		
		assertTrue(b);
		assertEquals("2017-01-07 14:35:56,366", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss,SSS").format(instance.getDateTime()));
		assertEquals("DEBUG", instance.getLogLevel());
		assertEquals("ORA-676784", instance.getErrorCode());
		assertEquals("root", instance.getComponent());
		assertEquals("No more", instance.getMessage());
		assertEquals("LogManager", instance.getClazz());
	}
	
	@Test
	public void testProcess_unsuccessful_noHeader() {
		String line = "..* 2017-01-07 14:35:56,366 [DEBUG].*root: SystemList is called - admin_system.views";
		
		Systm systm = Systm.builder().logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [[~LOGLEVEL]] [~COMPONENT]:").build();
		instance.setSystm(systm);
		
		boolean b = instance.process(line);
		
		assertFalse(b);
	}

}
