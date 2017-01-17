package org.reaction.common.domain;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.reaction.common.exception.ReactionRuntimeException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;


public class MaintenanceWindow {

	
	private Map<String,List<String>> maintenanceWindow = null;
	
	
	public MaintenanceWindow() {
	}
	
	public MaintenanceWindow(String maintenanceWindowJson) {
		if (maintenanceWindowJson != null && maintenanceWindowJson.length() > 0) {
			ObjectMapper mapper = new ObjectMapper();
			try {
				maintenanceWindow = mapper.readValue(maintenanceWindowJson, new TypeReference<Map<String,List<String>>>(){});
			} catch (IOException e) {
				throw new ReactionRuntimeException("The value in the maintenanceWindow column is not a valid JSON!", e);
			}
		}
	}
	
	
	/*
		{ "Sun": "14:00-04:00",
		  "Mon": "23:00-04:00",
		  "Tue": "23:00-04:00",
		  "Wed": "23:00-04:00",
		  "Thu": "23:00-04:00",
		  "Fri": "23:00-04:00",
		  "Sat": "20:00-04:00" }
		
		{ "Sun": "14:00-04:00",
		  "Tue": "01:00-04:00",
		  "Wed": "01:00-04:00",
		  "Thu": "01:00-04:00",
		  "Fri": "01:00-04:00",
		  "Sat": ["01:00-04:00", "20:00-04:00"] }
	 */
	public boolean isInMaintenanceWindow() {
		if (maintenanceWindow == null || maintenanceWindow.isEmpty()) {
			return false;
		}
		
		LocalDateTime now = LocalDateTime.now();
		List<String> periods = maintenanceWindow.get(now.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.US));
		
		// it might mean that:
		//   - on this day there isn't a maintenance period
		//   - the previous day covers this day too (see above the Sunday in the 2nd example)
		if (periods == null) {
			// check if the previous day covers this day too
			LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
			periods = maintenanceWindow.get(yesterday.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.US));
		}
		return periods == null ? false : checkPeriods(now, periods);
	}


	public Calendar nextInMaintenanceWindow() {
		if (maintenanceWindow == null || maintenanceWindow.isEmpty()) {
			return null;
		}

		LocalDateTime now = LocalDateTime.now();
		DayOfWeek dayOfWeek = now.getDayOfWeek();
		List<String> periods = null;
		boolean found = false;
		do {
			periods = maintenanceWindow.get(dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US));
			
			if (periods != null) {
				// find the date in the 'periods' that is older than the current date
				for(String period : periods) {
					String[] twoPeriods = period.split("-");
					String[] hourMin = twoPeriods[0].split(":");
					LocalDateTime ldt = LocalDateTime.of(now.toLocalDate(), LocalTime.of(Integer.parseInt(hourMin[0]), Integer.parseInt(hourMin[1]), 0, 0));
					if (ldt.isAfter(now)) {
						return new GregorianCalendar(ldt.getYear(), ldt.getMonthValue(), ldt.getDayOfMonth(), ldt.getHour(), ldt.getMinute(), 0);
					}
				}
			}
			
			dayOfWeek = dayOfWeek.plus(1);
			if (!found && now.getDayOfWeek().equals(dayOfWeek)) {
				throw new ReactionRuntimeException("Cannot find the next maintenance window!");
			}
		} while(!found);
		
		return null;
	}

	
	private boolean checkPeriods(LocalDateTime now, List<String> periods) {
		// check if the prev day (yesterday) really contains a period that overflows to the next day (today) , i.e. end of period < start of period
		for(String period : periods) {
			// if the startAndEnd is not null that it means that the period overflows
			if (isOverFlowed(period)) {
				LocalDateTime[] startAndEnd = getStartAndEnd(period, now);
				return now.isAfter(startAndEnd[0]) && now.isBefore(startAndEnd[1]);
			}
		}
		// there isn't maintenance window for this day
		return false;
	}


	private LocalDateTime[] getStartAndEnd(String period, LocalDateTime now) {
		try {
			LocalDateTime[] localDateTimes = new LocalDateTime[2];
			String[] twoPeriods = period.split("-");
			String[] hourMin = twoPeriods[0].split(":");
			localDateTimes[0] = LocalDateTime.of(now.toLocalDate(), LocalTime.of(Integer.parseInt(hourMin[0]), Integer.parseInt(hourMin[1]), 0, 0));
			hourMin = twoPeriods[1].split(":");
			localDateTimes[1] = LocalDateTime.of(now.toLocalDate(), LocalTime.of(Integer.parseInt(hourMin[0]), Integer.parseInt(hourMin[1]), 0, 0));
			return localDateTimes;
		} catch(Exception e) {
			throw new ReactionRuntimeException("The value '" + period + "' is not a valid time period (01:00-04:00)!", e);
		}
	}


	// 01:00-04:00
	private boolean isOverFlowed(String period) {
		try {
			String[] twoPeriods = period.split("-");
			if (Integer.parseInt(twoPeriods[0].replace(":", "")) > Integer.parseInt(twoPeriods[1].replace(":", ""))) {
				return true;
			} else {
				return false;
			}
		} catch(Exception e) {
			throw new ReactionRuntimeException("The value '" + period + "' is not a valid time period (01:00-04:00)!", e);
		}
	}

	@Override
	public String toString() {
		return maintenanceWindow.toString();
	}


	
}