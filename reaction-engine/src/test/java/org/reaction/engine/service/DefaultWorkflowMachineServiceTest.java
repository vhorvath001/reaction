package org.reaction.engine.service;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Matchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.Assert.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.contants.EventTypeEnum;
import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.MaintenanceWindow;
import org.reaction.common.domain.Systm;
import org.reaction.common.domain.Workflow;
import org.reaction.common.domain.task.ExternalTask;
import org.reaction.common.exception.ReactionWorkflowException;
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
public class DefaultWorkflowMachineServiceTest {

	
	@Autowired
	private DefaultWorkflowMachineService instance;
	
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
	//  - no maintenance window
	//  - there are tasks to be executed
	@Test
	public void testStartIt_successful_noMaintenanceWindow_thereAreTasksToBeExecuted() throws ReactionWorkflowException {
		MaintenanceWindow maintenanceWindow = new MaintenanceWindow(
						"{ \"Sun\": [\"14:00-04:00\"]," +
						  "\"Mon\": [\"23:00-04:00\"]," + 
						  "\"Tue\": [\"23:00-04:00\"]," +
						  "\"Wed\": [\"23:00-04:00\"]," +
						  "\"Thu\": [\"23:00-04:00\"]," +
						  "\"Fri\": [\"23:00-04:00\"]," +
						  "\"Sat\": [\"20:00-04:00\"] }",
						  mockedClock);
		Systm system = Systm.builder().maintenanceWindow(maintenanceWindow).build();
		Workflow workflow = Workflow.builder().id(13l).build();
		ErrorSource errorSource = ErrorSource.builder().system(system)
				                                       .workflow(workflow ).build();
		Event event = Event.builder().errorSource(errorSource )
				                     .eventType(EventTypeEnum.INITIATED_BY_LOG).build();
		// creating the expectations in mocks
		//    for mockedEventService
		Event savedEvent = Event.builder().identifier("1")
                                          .id(0l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedClock
		when(mockedClock.instant()).thenReturn(Instant.parse("2017-01-27T23:15:30.00Z"));
		when(mockedClock.getZone()).thenReturn(ZoneId.systemDefault());
		
		
		write test first for MAintenanceWindow!!!!!!
		
		
		//    for mockedTaskService		
		when(mockedTaskService.getTopByWorkflowEntityOrderByOrderAsc(any(Workflow.class))).thenReturn(mockedCommand);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		//    for mockedCommand
		doNothing().when(mockedCommand).execute(any(EventLife.class));
		
		// call the method to be tested
		instance.startIt(event);
		
		// check & verify
		ArgumentCaptor<Workflow> captorWorkflow = ArgumentCaptor.forClass(Workflow.class);
		verify(mockedTaskService,times(1)).getTopByWorkflowEntityOrderByOrderAsc(captorWorkflow.capture());
		assertEquals(workflow.getId(), captorWorkflow.getValue().getId());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertEquals(savedEvent, captorEventLife.getValue().getEvent());
		assertEquals(mockedCommand, captorEventLife.getValue().getTask());
		assertEquals(EventStatusEnum.STARTED, captorEventLife.getValue().getEventStatus());
		assertEquals(0, captorEventLife.getValue().getOrder().intValue());
		
		verify(mockedCommand, times(1)).execute(captorEventLife.getValue());
	}
	
	
    @Configuration
    @Import(DefaultWorkflowMachineService.class)
    static class Config {
    }

}
