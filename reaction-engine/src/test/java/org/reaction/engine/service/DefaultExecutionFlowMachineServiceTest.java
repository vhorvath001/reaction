package org.reaction.engine.service;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Matchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Calendar;

import static org.junit.Assert.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.contants.EventTypeEnum;
import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.MaintenanceWindow;
import org.reaction.common.domain.ScheduledTask;
import org.reaction.common.domain.Systm;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledTaskService;
import org.reaction.engine.persistence.service.TaskService;
import org.reaction.engine.scheduling.Scheduler;
import org.reaction.engine.tasks.ExternalTaskCommand;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit4.SpringRunner;


@RunWith(SpringRunner.class)
public class DefaultExecutionFlowMachineServiceTest {

	
	@Autowired
	private DefaultExecutionFlowMachineService instance;
	
	@MockBean
	private EventService mockedEventService;
	@MockBean
	private EventLifeService mockedEventLifeService;
	@MockBean
	private TaskService mockedTaskService;
	@MockBean
	private ScheduledTaskService mockedScheduledTaskService;
	@MockBean
	private Scheduler mockedScheduler;
	@MockBean
	private ExternalTaskCommand mockedCommand;
	@MockBean
	private Clock mockedClock;

	
	// successful start
	//  - in the maintenance window
	//  - there are tasks to be executed
	@Test
	public void testStartIt_successful_inMaintenanceWindow_thereAreTasksToBeExecuted() throws ReactionExecutionFlowException {
		MaintenanceWindow maintenanceWindow = new MaintenanceWindow(
						"{ \"Sun\": [\"14:00-04:00\"]," +
						"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
						"  \"Tue\": [\"23:00-04:00\"]," +
						"  \"Wed\": [\"23:00-04:00\"]," +
						"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
						"  \"Fri\": [\"23:00-04:00\"]," +
						"  \"Sat\": [\"20:00-04:00\"] }",		
						mockedClock);
		Systm system = Systm.builder().maintenanceWindow(maintenanceWindow).build();
		ExecutionFlow executionFlow = ExecutionFlow.builder().id(13l).build();
		ErrorDetector errorDetector = ErrorDetector.builder().system(system)
				                                       .executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector)
				                     .eventType(EventTypeEnum.INITIATED_BY_LOG).build();
		// creating the expectations in mocks
		//    for mockedEventService
		Event savedEvent = Event.builder().identifier("1")
                                          .id(0l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-27T23:15:30.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		//    for mockedTaskService		
		when(mockedTaskService.getTopByExecutionFlowEntityOrderByOrderAsc(any(ExecutionFlow.class))).thenReturn(mockedCommand);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		//    for mockedCommand
		doNothing().when(mockedCommand).execute(any(EventLife.class));
		
		// call the method to be tested
		instance.startIt(event);
		
		// check & verify
		ArgumentCaptor<ExecutionFlow> captorExecutionFlow = ArgumentCaptor.forClass(ExecutionFlow.class);
		verify(mockedTaskService,times(1)).getTopByExecutionFlowEntityOrderByOrderAsc(captorExecutionFlow.capture());
		assertEquals(executionFlow.getId(), captorExecutionFlow.getValue().getId());
		
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService,times(1)).save(captorEvent.capture());
		assertEquals(false, captorEvent.getValue().getSuccessful());

		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertEquals(savedEvent, captorEventLife.getValue().getEvent());
		assertEquals(mockedCommand, captorEventLife.getValue().getTask());
		assertEquals(EventStatusEnum.STARTED, captorEventLife.getValue().getEventStatus());
		assertEquals(0, captorEventLife.getValue().getOrder().intValue());
		
		verify(mockedCommand, times(1)).execute(captorEventLife.getValue());
		
		verifyNoMoreInteractions(mockedEventService, mockedEventLifeService, mockedTaskService, mockedScheduledTaskService, mockedScheduler);
	}
	
	
	// successful start
	//  - in the maintenance window
	//  - there are NOT tasks to be executed
	@Test
	public void testStartIt_successful_inMaintenanceWindow_thereAreNotTasksToBeExecuted() throws ReactionExecutionFlowException {
		MaintenanceWindow maintenanceWindow = new MaintenanceWindow(
						"{ \"Sun\": [\"14:00-04:00\"]," +
						"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
						"  \"Tue\": [\"23:00-04:00\"]," +
						"  \"Wed\": [\"23:00-04:00\"]," +
						"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
						"  \"Fri\": [\"23:00-04:00\"]," +
						"  \"Sat\": [\"20:00-04:00\"] }",		
						mockedClock);
		Systm system = Systm.builder().maintenanceWindow(maintenanceWindow).build();
		ExecutionFlow executionFlow = ExecutionFlow.builder().id(13l).build();
		ErrorDetector errorDetector = ErrorDetector.builder().system(system)
				                                       .executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector )
				                     .eventType(EventTypeEnum.INITIATED_BY_LOG).build();
		// creating the expectations in mocks
		//    for mockedEventService
		Event savedEvent = Event.builder().identifier("1")
                                          .id(0l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-27T23:15:30.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		//    for mockedTaskService		
		when(mockedTaskService.getTopByExecutionFlowEntityOrderByOrderAsc(any(ExecutionFlow.class))).thenReturn(null);
		
		// call the method to be tested
		instance.startIt(event);
		
		// check & verify
		ArgumentCaptor<ExecutionFlow> captorExecutionFlow = ArgumentCaptor.forClass(ExecutionFlow.class);
		verify(mockedTaskService,times(1)).getTopByExecutionFlowEntityOrderByOrderAsc(captorExecutionFlow.capture());
		assertEquals(executionFlow.getId(), captorExecutionFlow.getValue().getId());
		
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService,times(1)).save(captorEvent.capture());
		assertEquals(false, captorEvent.getValue().getSuccessful());
		
		verifyNoMoreInteractions(mockedEventService, mockedEventLifeService, mockedTaskService, mockedScheduledTaskService, mockedScheduler, mockedCommand);
	}

	
	// successful start
	//  - NOT in the maintenance window
	@Test
	public void testStartIt_successful_notInMaintenanceWindow_thereAreTasksToBeExecuted() throws ReactionExecutionFlowException {
		MaintenanceWindow maintenanceWindow = new MaintenanceWindow(
						"{ \"Sun\": [\"14:00-04:00\"]," +
						"  \"Mon\": [\"23:00-01:00\", \"01:30-02:00\", \"03:00-06:00\"]," +
						"  \"Tue\": [\"23:00-04:00\"]," +
						"  \"Wed\": [\"23:00-04:00\"]," +
						"  \"Thu\": [\"23:00-01:00\", \"01:30-02:00\"]," +
						"  \"Fri\": [\"23:00-04:00\"]," +
						"  \"Sat\": [\"20:00-04:00\"] }",		
						mockedClock);
		Systm system = Systm.builder().maintenanceWindow(maintenanceWindow).build();
		ExecutionFlow executionFlow = ExecutionFlow.builder().id(13l).build();
		ErrorDetector errorDetector = ErrorDetector.builder().system(system)
				                                       .executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector )
				                     .eventType(EventTypeEnum.INITIATED_BY_LOG).build();
		// creating the expectations in mocks
		//    for mockedEventService
		Event savedEvent = Event.builder().identifier("1")
                                          .id(0l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-27T16:15:30.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		//    for mockedScheduledTaskService
		ScheduledTask storedScheduledTask = ScheduledTask.builder().build();
		when(mockedScheduledTaskService.save(any(ScheduledTask.class))).thenReturn(storedScheduledTask);
		//    for mockedScheduler
		doNothing().when(mockedScheduler).schedule(storedScheduledTask);
		
		// call the method to be tested
		instance.startIt(event);
		
		// check & verify
		verify(mockedEventService,times(1)).save(any(Event.class));

		ArgumentCaptor<ScheduledTask> captorScheduledTask = ArgumentCaptor.forClass(ScheduledTask.class);
		verify(mockedScheduledTaskService, times(1)).save(captorScheduledTask.capture());
		assertEquals(2017, captorScheduledTask.getValue().getScheduledStartDate().get(Calendar.YEAR));
		assertEquals(0, captorScheduledTask.getValue().getScheduledStartDate().get(Calendar.MONTH));
		assertEquals(27, captorScheduledTask.getValue().getScheduledStartDate().get(Calendar.DAY_OF_MONTH));
		assertEquals(23, captorScheduledTask.getValue().getScheduledStartDate().get(Calendar.HOUR_OF_DAY));
		assertEquals(0, captorScheduledTask.getValue().getScheduledStartDate().get(Calendar.MINUTE));
		assertEquals(0, captorScheduledTask.getValue().getScheduledStartDate().get(Calendar.SECOND));
		assertFalse(captorScheduledTask.getValue().getIsStarted());
		assertEquals(savedEvent, captorScheduledTask.getValue().getEvent());
		
		verify(mockedScheduler, times(1)).schedule(storedScheduledTask);
		
		verifyNoMoreInteractions(mockedEventService, mockedEventLifeService, mockedTaskService, mockedScheduledTaskService, mockedScheduler, mockedCommand);
	}

	
	@Configuration
    @Import(DefaultExecutionFlowMachineService.class)
    static class Config {
    }

}
