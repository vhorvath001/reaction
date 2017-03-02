package org.reaction.worker.log;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.format.DateTimeFormatter;

import org.junit.Before;
import org.junit.Test;
import org.reaction.common.domain.Systm;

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
	public void testProcess_successful_notAll2() {
		String line = "2017-03-01 16:01:58,027 INFO  [stdout] (Hibernate Search: collectionsloader-3)         this_.DICT_ENTRY_ID as DICT9_27_0_";
		
		Systm systm = Systm.builder().logHeaderPattern("[~DATE:yyyy-MM-dd HH:mm:ss,SSS] [~LOGLEVEL]  [[~COMPONENT]] ([~UNKNOWN])").build();
		instance.setSystm(systm);
		
		boolean b = instance.process(line);
		
		assertTrue(b);
		assertEquals("2017-03-01 16:01:58,027", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss,SSS").format(instance.getDateTime()));
		assertEquals("INFO", instance.getLogLevel());
		assertEquals("stdout", instance.getComponent());
		assertEquals("Hibernate Search: collectionsloader-3", instance.getUnknown().get(0));
	} 
	

	@Test
	public void testProcess_successful_notAll3() {
		String line = "..INFO 2017-03-01 16:01:58,027.  [stdout] (Hibernate Search: collectionsloader-3)         this_.DICT_ENTRY_ID as DICT9_27_0_";
		
		Systm systm = Systm.builder().logHeaderPattern("..[~LOGLEVEL] [~DATE:yyyy-MM-dd HH:mm:ss,SSS].  [[~COMPONENT]] ([~UNKNOWN])").build();
		instance.setSystm(systm);
		
		boolean b = instance.process(line);
		
		assertTrue(b);
		assertEquals("2017-03-01 16:01:58,027", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss,SSS").format(instance.getDateTime()));
		assertEquals("INFO", instance.getLogLevel());
		assertEquals("stdout", instance.getComponent());
		assertEquals("Hibernate Search: collectionsloader-3", instance.getUnknown().get(0));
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
