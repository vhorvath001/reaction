package org.reaction.common.domain;

import static org.junit.Assert.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Calendar;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.reaction.common.exception.ReactionRuntimeException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;


//@RunWith(SpringJUnit4ClassRunner.class)
public class MaintenanceWindowTest {

	private MaintenanceWindow instance;
	private Clock mockedClock;
	
	
	@Before
	public void setUp() {
		mockedClock = mock(Clock.class);
	}
	
	
	@Test
	public void testConstructor_successful() {
		String json =
				"{ \"Sun\": [\"14:00-04:00\"]," +
				"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Wed\": [\"23:00-04:00\"]," +
				"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
				"  \"Fri\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json, mockedClock);
		verifyNoMoreInteractions(mockedClock);
	}

	@Test
	public void testConstructor_unsuccessful_invalidJsonText() {
		String json =
				"{ \"Sun\": [\"14:00-04:00\"]," +
				"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  Tue [\"23:00-04:00\"]," +
				"  \"Wed\": [\"23:00-04:00\"]," +
				"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
				"  \"Fri\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";
		try {
			instance = new MaintenanceWindow(json, mockedClock);
			fail("ReactionRuntimeException should have been thrown!");
		} catch(ReactionRuntimeException e) {
			assertEquals("The value in the maintenanceWindow column is not a valid JSON!", e.getMessage());
		}
		verifyNoMoreInteractions(mockedClock);
	}
	
	
	// I will pass Wednesday 23:11 that is in the maintenance window
	@Test
	public void testIsInMaintenanceWindow_successful_inTheMaintenanceWindow() {
		String json =
				"{ \"Sun\": [\"14:00-04:00\"]," +
				"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Wed\": [\"23:00-04:00\"]," +
				"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
				"  \"Fri\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";
		instance = new MaintenanceWindow(json, mockedClock);
		
		// creating the expectations in mocks
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-25T23:11:00.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));

		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertTrue(is);
		verify(mockedClock, times(1)).instant();
		verify(mockedClock, times(1)).getZone();		
		verifyNoMoreInteractions(mockedClock);
	}


	// I will pass Sunday 01:11 that is in the maintenance window (-> \"Sat\": [\"20:00-04:00\"])
	@Test
	public void testIsInMaintenanceWindow_successful_inTheMaintenanceWindow_overflow() {
		String json =
				"{ \"Sun\": [\"14:00-04:00\"]," +
				"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Wed\": [\"23:00-04:00\"]," +
				"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
				"  \"Fri\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json, mockedClock);

		// creating the expectations in mocks
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-29T01:11:00.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		
		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertTrue(is);
		verify(mockedClock, times(1)).instant();
		verify(mockedClock, times(1)).getZone();
		verifyNoMoreInteractions(mockedClock);
	}

	
	// I will pass Monday 23:11 that is in the maintenance window
	@Test
	public void testIsInMaintenanceWindow_successful_inTheMaintenanceWindow_overflow2() {
		String json =
				"{ \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json, mockedClock);

		// creating the expectations in mocks
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-30T23:11:00.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		
		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertTrue(is);
		verify(mockedClock, times(1)).instant();
		verify(mockedClock, times(1)).getZone();
		verifyNoMoreInteractions(mockedClock);
	}


	// I will pass Tuesday 00:11 that is in the maintenance window
	@Test
	public void testIsInMaintenanceWindow_successful_inTheMaintenanceWindow_overflow3() {
		String json =
				"{ \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json, mockedClock);

		// creating the expectations in mocks
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-24T00:11:00.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		
		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertTrue(is);
		verify(mockedClock, times(1)).instant();
		verify(mockedClock, times(1)).getZone();
		verifyNoMoreInteractions(mockedClock);
	}


	// I will pass Sunday 03:11 that is in the maintenance window
	@Test
	public void testIsInMaintenanceWindow_successful_inTheMaintenanceWindow_overflow4() {
		String json =
				"{ \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json, mockedClock);

		// creating the expectations in mocks
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-29T03:11:00.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		
		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertTrue(is);
		verify(mockedClock, times(1)).instant();
		verify(mockedClock, times(1)).getZone();
		verifyNoMoreInteractions(mockedClock);
	}

	
	// I will pass Wednesday 23:11 that should be in the maintenance window but the json is wrong
	@Test
	public void testIsInMaintenanceWindow_unsuccessful_wrongDayName() {
		String json =
				"{ \"Sun\": [\"14:00-04:00\"]," +
				"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-23:30\", \"23:50-04:00\"]," +
				"  \"Wep\": [\"23:00-04:00\"]," +
				"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
				"  \"Fri\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json, mockedClock);

		// creating the expectations in mocks
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-25T23:11:00.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		
		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertFalse(is);
		verify(mockedClock, times(1)).instant();
		verify(mockedClock, times(1)).getZone();
		verifyNoMoreInteractions(mockedClock);
	}


	// I will pass Sunday 15:11 that is in the maintenance window
	@Test
	public void testIsInMaintenanceWindow_unsuccessful_wrongPeriod() {
		String json =
				"{ \"Sun\": [\"14:00=04:00\"]," +
				"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Wed\": [\"23:00-04:00\"]," +
				"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
				"  \"Fri\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json, mockedClock);

		// creating the expectations in mocks
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-29T15:11:00.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));

		// call the method to be tested
		try {
			instance.isInMaintenanceWindow();
			fail("ReactionRuntimeException should have been thrown!");
		} catch(ReactionRuntimeException e) {
			assertEquals("The value '" + "14:00=04:00" + "' is not a valid time period (01:00-04:00)!", e.getMessage());
		}
		verify(mockedClock, times(1)).instant();
		verify(mockedClock, times(1)).getZone();
		verifyNoMoreInteractions(mockedClock);
	}

	
	// I will pass 2017.01.29 Sunday 22:11
	@Test
	public void testNextInMaintenanceWindow_successful1() {
		String json =
				"{ \"Sun\": [\"14:00-22:00\"]," +
				"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Wed\": [\"23:00-04:00\"]," +
				"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
				"  \"Fri\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json, mockedClock);

		// creating the expectations in mocks
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-29T22:11:00.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		
		// call the method to be tested
		Calendar next = instance.nextInMaintenanceWindow();
		
		// check
		// Monday 01:30
		assertEquals(2017, next.get(Calendar.YEAR));
		assertEquals(0, next.get(Calendar.MONTH));
		assertEquals(30, next.get(Calendar.DAY_OF_MONTH));
		assertEquals(1, next.get(Calendar.HOUR));
		assertEquals(30, next.get(Calendar.MINUTE));
		assertEquals(0, next.get(Calendar.SECOND));
		assertEquals(0, next.get(Calendar.MILLISECOND));
		verify(mockedClock, times(1)).instant();
		verify(mockedClock, times(1)).getZone();
		verifyNoMoreInteractions(mockedClock);
	}


	// I will pass 2017.01.30 Monday 01:11
	@Test
	public void testNextInMaintenanceWindow_successful2() {
		String json =
				"{ \"Sun\": [\"14:00-22:00\"]," +
				"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Wed\": [\"23:00-04:00\"]," +
				"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
				"  \"Fri\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json,mockedClock);

		// creating the expectations in mocks
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-30T01:11:00.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		
		// call the method to be tested
		Calendar next = instance.nextInMaintenanceWindow();
		
		// check
		// Monday 01:30
		assertEquals(2017, next.get(Calendar.YEAR));
		assertEquals(0, next.get(Calendar.MONTH));
		assertEquals(30, next.get(Calendar.DAY_OF_MONTH));
		assertEquals(1, next.get(Calendar.HOUR));
		assertEquals(30, next.get(Calendar.MINUTE));
		assertEquals(0, next.get(Calendar.SECOND));
		assertEquals(0, next.get(Calendar.MILLISECOND));
		verify(mockedClock, times(1)).instant();
		verify(mockedClock, times(1)).getZone();
		verifyNoMoreInteractions(mockedClock);
	}

}
