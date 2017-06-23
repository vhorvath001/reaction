package org.reaction.engine.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.List;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.domain.MaintenanceWindow;
import org.reaction.common.domain.Systm;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.auth.AuthQuery;
import org.reaction.engine.mail.ReactionMailSender;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ExecutionFlowService;
import org.reaction.engine.persistence.service.SystmService;
import org.reaction.engine.persistence.service.TaskService;
import org.reaction.engine.scheduling.Scheduler;
import org.reaction.engine.tasks.ExternalTaskCommand;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit4.SpringRunner;


@RunWith(SpringRunner.class)
public class DefaultExecutionFlowMachineServiceTest_startIt {

	
	@Autowired
	private DefaultExecutionFlowMachineService instance;
	
	@MockBean
	private EventService mockedEventService;
	@MockBean
	private EventLifeService mockedEventLifeService;
	@MockBean
	private TaskService mockedTaskService;
	@MockBean
	private Scheduler mockedScheduler;
	@MockBean
	private ExternalTaskCommand mockedCommand;
	@MockBean
	private Clock mockedClock;
	@MockBean
	private ExecutionFlowService mockedExecutionFlowService;
	@MockBean
	private SystmService mockedSystmService;
	@MockBean
	private AuthQuery mockedAuthQuery;
	@MockBean
	private ReactionMailSender mockedMailSender;
	
	// successful start
	//  - in the maintenance window
	//  - there are tasks to be executed
	//  - no confirmation was needed
	//  - initiated BY_LOG
	//  - the execution flow is not frozen yet
	//  - there is at least one task in the flow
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
		ExecutionFlow executionFlow = ExecutionFlow.builder().id(13l)
															 .confirmationNeeded(false).build();
		ErrorDetector errorDetector = ErrorDetector.builder().system(system)
				                                       .executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector)
				                     .initiatedBy(EventInitiatorEnum.BY_LOG)
				                     .build();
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

		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertEquals(savedEvent, captorEventLife.getValue().getEvent());
		assertEquals(mockedCommand, captorEventLife.getValue().getTask());
		assertEquals(EventStatusEnum.STARTED, captorEventLife.getValue().getEventStatus());
		assertEquals(0, captorEventLife.getValue().getOrder().intValue());
		
		verify(mockedCommand, times(1)).execute(captorEventLife.getValue());
		
		verifyNoMoreInteractions(mockedEventService, mockedEventLifeService, mockedTaskService, mockedScheduler, mockedCommand, mockedExecutionFlowService, mockedSystmService, mockedAuthQuery, mockedMailSender);
	}
	
	
	// successful start
	//  - there is NOT any task in the flow
	//  - in the maintenance window
	//  - there are tasks to be executed
	//  - no confirmation was needed
	//  - initiated BY_LOG
	//  - the execution flow is not frozen yet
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
		ExecutionFlow executionFlow = ExecutionFlow.builder().id(13l)
															 .confirmationNeeded(false).build();
		ErrorDetector errorDetector = ErrorDetector.builder().system(system)
				                                       .executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector )
				                     .initiatedBy(EventInitiatorEnum.BY_LOG).build();
		// creating the expectations in mocks
		//    for mockedEventService
		Event savedEvent = Event.builder().identifier("1")
                                          .id(0l)
                                          .errorDetector(errorDetector ).build();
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
		verify(mockedEventService,times(2)).save(captorEvent.capture());
		List<Event> capturedEvents = captorEvent.getAllValues();
		//         first save
		assertEquals(EventStatusEnum.STARTED, capturedEvents.get(0).getStatus());
		//         first save
		assertEquals(EventStatusEnum.FINISHED, capturedEvents.get(1).getStatus());
		
		verifyNoMoreInteractions(mockedEventService, mockedEventLifeService, mockedTaskService, mockedScheduler, mockedCommand, mockedExecutionFlowService, mockedSystmService, mockedAuthQuery, mockedMailSender);
	}

	
	// successful start
	//  - NOT in the maintenance window
	//  - there are tasks to be executed
	//  - no confirmation was needed
	//  - initiated BY_LOG
	//  - the execution flow is not frozen yet
	//  - there is at least one task in the flow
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
		ExecutionFlow executionFlow = ExecutionFlow.builder().id(13l)
															 .confirmationNeeded(false).build();
		ErrorDetector errorDetector = ErrorDetector.builder().system(system)
				                                       .executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector )
									 .initiatedBy(EventInitiatorEnum.BY_LOG).build();
		// creating the expectations in mocks
		//    for mockedEventService
		Event savedEvent = Event.builder().identifier("1")
                                          .id(0l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-27T16:15:30.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.of("Europe/London"));
		
		// call the method to be tested
		instance.startIt(event);
		
		// check & verify
		verify(mockedEventService,times(1)).save(any(Event.class));

//		ArgumentCaptor<ScheduledEvent> captorScheduledEvent = ArgumentCaptor.forClass(ScheduledEvent.class);
//		verify(mockedScheduledEventService, times(1)).save(captorScheduledEvent.capture());
//		assertEquals(2017, captorScheduledEvent.getValue().getScheduledStartDate().get(Calendar.YEAR));
//		assertEquals(0, captorScheduledEvent.getValue().getScheduledStartDate().get(Calendar.MONTH));
//		assertEquals(27, captorScheduledEvent.getValue().getScheduledStartDate().get(Calendar.DAY_OF_MONTH));
//		assertEquals(23, captorScheduledEvent.getValue().getScheduledStartDate().get(Calendar.HOUR_OF_DAY));
//		assertEquals(0, captorScheduledEvent.getValue().getScheduledStartDate().get(Calendar.MINUTE));
//		assertEquals(0, captorScheduledEvent.getValue().getScheduledStartDate().get(Calendar.SECOND));
//		assertFalse(captorScheduledEvent.getValue().getIsStarted());
//		assertEquals(savedEvent, captorScheduledEvent.getValue().getEvent());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService,times(1)).save(captorEventLife.capture());
		assertEquals(EventStatusEnum.SCHEDULED, captorEventLife.getValue().getEventStatus());
		assertEquals(-1, captorEventLife.getValue().getOrder().intValue());
		assertNotNull(captorEventLife.getValue().getDate());		
		
		verifyNoMoreInteractions(mockedEventService, mockedEventLifeService, mockedTaskService, mockedScheduler, mockedCommand, mockedExecutionFlowService, mockedSystmService, mockedAuthQuery, mockedMailSender);
	}

	
	// successful start
	//  - confirmation WAS needed
	//  - in the maintenance window
	//  - there are tasks to be executed
	//  - initiated BY_LOG
	//  - the execution flow is not frozen yet
	//  - there is at least one task in the flow
	@Test
	public void testStartIt_successful_confirmationNeeded() throws ReactionExecutionFlowException {
		Systm system = Systm.builder().build();
		ExecutionFlow executionFlow = ExecutionFlow.builder().id(13l)
															 .confirmationNeeded(true).build();
		ErrorDetector errorDetector = ErrorDetector.builder().system(system)
															 .executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector )
									 .initiatedBy(EventInitiatorEnum.BY_LOG).build();
		// creating the expectations in mocks
		//    for mockedEventService
		Event savedEvent = Event.builder().identifier("1")
		                                  .id(0l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		
		// call the method to be tested
		instance.startIt(event);
		
		// check & verify
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService,times(1)).save(captorEvent.capture());
		assertEquals(EventStatusEnum.CONFIRMATION_NEEDED, captorEvent.getValue().getStatus());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService,times(1)).save(captorEventLife.capture());
		assertEquals(EventStatusEnum.CONFIRMATION_NEEDED, captorEventLife.getValue().getEventStatus());
		assertEquals(-2, captorEventLife.getValue().getOrder().intValue());
		assertNotNull(captorEventLife.getValue().getDate());

		verifyNoMoreInteractions(mockedEventService, mockedEventLifeService, mockedTaskService, mockedScheduler, mockedCommand, mockedExecutionFlowService, mockedSystmService, mockedAuthQuery, mockedMailSender);
	}
	
	
	@After
	public void clearMocks() {
		Mockito.reset(mockedEventService);
		Mockito.reset(mockedEventLifeService);
		Mockito.reset(mockedTaskService);
		Mockito.reset(mockedScheduler);
		Mockito.reset(mockedCommand);
		Mockito.reset(mockedExecutionFlowService);
		Mockito.reset(mockedSystmService);
		Mockito.reset(mockedAuthQuery);
		Mockito.reset(mockedMailSender);
	}

	
	@Configuration
    @Import(DefaultExecutionFlowMachineService.class)
    static class Config {
    }

}
