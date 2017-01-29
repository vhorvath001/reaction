package org.reaction.common.domain;

import static org.junit.Assert.assertEquals;

import java.util.Calendar;

import static org.junit.Assert.*;

import org.junit.Test;
import org.reaction.common.exception.ReactionRuntimeException;

public class MaintenanceWindowTest {

	private MaintenanceWindow instance;
	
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
		instance = new MaintenanceWindow(json);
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
			instance = new MaintenanceWindow(json);
			fail("ReactionRuntimeException should have been thrown!");
		} catch(ReactionRuntimeException e) {
			assertEquals("The value in the maintenanceWindow column is not a valid JSON!", e.getMessage());
		}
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
		instance = new MaintenanceWindow(json);

		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertTrue(is);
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
		instance = new MaintenanceWindow(json);

		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertTrue(is);
	}

	
	// I will pass Monday 23:11 that is in the maintenance window
	@Test
	public void testIsInMaintenanceWindow_successful_inTheMaintenanceWindow_overflow2() {
		String json =
				"{ \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json);

		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertTrue(is);
	}


	// I will pass Tuesday 00:11 that is in the maintenance window
	@Test
	public void testIsInMaintenanceWindow_successful_inTheMaintenanceWindow_overflow3() {
		String json =
				"{ \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json);

		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertTrue(is);
	}


	// I will pass Sunday 03:11 that is in the maintenance window
	@Test
	public void testIsInMaintenanceWindow_successful_inTheMaintenanceWindow_overflow4() {
		String json =
				"{ \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
				"  \"Tue\": [\"23:00-04:00\"]," +
				"  \"Sat\": [\"20:00-04:00\"] }";		
		instance = new MaintenanceWindow(json);

		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertTrue(is);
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
		instance = new MaintenanceWindow(json);

		// call the method to be tested
		boolean is = instance.isInMaintenanceWindow();
		
		// check
		assertFalse(is);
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
		instance = new MaintenanceWindow(json);

		// call the method to be tested
		try {
			instance.isInMaintenanceWindow();
			fail("ReactionRuntimeException should have been thrown!");
		} catch(ReactionRuntimeException e) {
			assertEquals("The value '" + "14:00=04:00" + "' is not a valid time period (01:00-04:00)!", e.getMessage());
		}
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
		instance = new MaintenanceWindow(json);

		// call the method to be tested
		Calendar next = instance.nextInMaintenanceWindow();
		
		// check
		// Monday 23:00
		assertEquals(2017, next.get(Calendar.YEAR));
		assertEquals(0, next.get(Calendar.MONTH));
		assertEquals(29, next.get(Calendar.DAY_OF_MONTH));
		assertEquals(23, next.get(Calendar.HOUR));
		assertEquals(0, next.get(Calendar.MINUTE));
		assertEquals(0, next.get(Calendar.SECOND));
		assertEquals(0, next.get(Calendar.MILLISECOND));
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
		instance = new MaintenanceWindow(json);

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
	}

}
