package org.reaction.engine.service;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;
import static org.junit.Assert.*;
import static org.mockito.Matchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

import java.util.Calendar;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.Workflow;
import org.reaction.common.exception.ReactionWorkflowException;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.utils.ErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit4.SpringRunner;


@RunWith(SpringRunner.class)
public class DefaultEventMachineServiceTest {

	
	@Autowired
	private DefaultEventMachineService instance;
	
	@MockBean
	private EventService mockedEventService;
	@MockBean()
	private WorkflowMachineService mockedWorkflowMachineService;
	@MockBean
	private EventLifeService mockedEventLifeService;
	@MockBean
	private ErrorHandler mockedErrorHandler;

	
	// successful process
	//    - one event is needed
	//    - the same workflow is not started
	//    - the end date of the latestEvent is not null
	@Test
	public void testProcessEvent_successful_oneEventNeeded_sameWorkflowNotStarted() throws ReactionWorkflowException {
		Workflow workflow = Workflow.builder().multipleEventsCnt(null).build();
		ErrorSource errorSource = ErrorSource.builder().workflow(workflow ).build();
		Event event = Event.builder().errorSource(errorSource).build(); 
		// creating the expectations in mocks
		//    for mockedEventService
		Calendar endDate = Calendar.getInstance();
		endDate.add(Calendar.HOUR_OF_DAY, -2);
		Event latestFinishedEvent = Event.builder().endDate(endDate).build();
		when(mockedEventService.getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestFinishedEvent);
		Event latestEvent = Event.builder().build();
		when(mockedEventService.getLatestEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestEvent);
		//    for mockedWorkflowMachineService
		doNothing().when(mockedWorkflowMachineService).startIt(event);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedWorkflowMachineService, times(1)).startIt(event);
		verify(mockedEventService, times(1)).getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow());
		verify(mockedEventService, times(1)).getLatestEventByWorkflow(event.getErrorSource().getWorkflow());
		
		verifyNoMoreInteractions(mockedEventService, mockedWorkflowMachineService, mockedEventLifeService, mockedErrorHandler);
	}
	
	
	// successful process
	//    - one event is needed
	//    - the same workflow is not started
	//    - the end date of the latestEvent is null
	@Test
	public void testProcessEvent_successful_oneEventNeeded_sameWorkflowNotStarted2() throws ReactionWorkflowException {
		Workflow workflow = Workflow.builder().multipleEventsCnt(null).build();
		ErrorSource errorSource = ErrorSource.builder().workflow(workflow ).build();
		Event event = Event.builder().errorSource(errorSource).build(); 
		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().endDate(null).build();
		when(mockedEventService.getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestFinishedEvent);
		Event latestEvent = Event.builder().build();
		when(mockedEventService.getLatestEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestEvent);
		//    for mockedWorkflowMachineService
		doNothing().when(mockedWorkflowMachineService).startIt(event);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedWorkflowMachineService, times(1)).startIt(event);
		verify(mockedEventService, times(1)).getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow());
		verify(mockedEventService, times(1)).getLatestEventByWorkflow(event.getErrorSource().getWorkflow());
		
		verifyNoMoreInteractions(mockedEventService, mockedWorkflowMachineService, mockedEventLifeService, mockedErrorHandler);
	}

	
	// successful process
	//    - one event is needed
	//    - the same workflow is started recently
	@Test
	public void testProcessEvent_successful_oneEventNeeded_sameWorkflowIsStarted() throws ReactionWorkflowException {
		Workflow workflow = Workflow.builder().multipleEventsCnt(null)
				                              .timeBetweenExecutions(2 * 60 * 60).build();
		ErrorSource errorSource = ErrorSource.builder().workflow(workflow ).build();
		Event event = Event.builder().errorSource(errorSource).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Calendar endDate = Calendar.getInstance();
		endDate.add(Calendar.HOUR_OF_DAY, -1);
		Event latestFinishedEvent = Event.builder().endDate(endDate).build();
		when(mockedEventService.getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestFinishedEvent);
		Event latestEvent = Event.builder().build();
		when(mockedEventService.getLatestEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestEvent);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow());
		verify(mockedEventService, times(1)).getLatestEventByWorkflow(event.getErrorSource().getWorkflow());

		verifyNoMoreInteractions(mockedEventService, mockedWorkflowMachineService, mockedEventLifeService, mockedErrorHandler);
	}

	
	// successful process
	//    - more events are needed
	//    - there isn't latest event yet	
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_noLatesetEventYet() throws ReactionWorkflowException {
		Workflow workflow = Workflow.builder().multipleEventsCnt(2).build();
		ErrorSource errorSource = ErrorSource.builder().workflow(workflow ).build();
		Event event = Event.builder().errorSource(errorSource).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().build();
		when(mockedEventService.getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestFinishedEvent);
		when(mockedEventService.getLatestEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(null);
		Event savedEvent = Event.builder().id(11l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow());
		verify(mockedEventService, times(1)).getLatestEventByWorkflow(event.getErrorSource().getWorkflow());
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService, times(1)).save(captorEvent.capture());
		assertNotNull(captorEvent.getValue().getFirstEventArrived());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(savedEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-1, captorEventLife.getValue().getOrder().intValue());

		verifyNoMoreInteractions(mockedEventService, mockedWorkflowMachineService, mockedEventLifeService, mockedErrorHandler);
	}
	
	
	// successful process
	//    - more events are needed
	//    - latest event not null
	//    - the event that arrived is in the timeframe (workflow.multipleEventsTimeframe) -> for example 3 NullPointerExcpetions have to arrive in one hour to start the workflow; the event is in this one hour timeframe
	//                first event arrived 30 min ago and the multipleEventsTimeframe is 60min
	//                3 events need to start the workflow (multipleEventsCnt) and so far we have 2 events
	//    - equal to count => workflow has to start
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_latesetEventNotNull_eventInTimeFrame_equalToMultipleEventsCnt() throws ReactionWorkflowException {
		Workflow workflow = Workflow.builder().multipleEventsCnt(3)
                                                    .multipleEventsTimeframe(1*60*60).build();
		ErrorSource errorSource = ErrorSource.builder().workflow(workflow ).build();
		Event event = Event.builder().errorSource(errorSource).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().build();
		when(mockedEventService.getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestFinishedEvent);
		Calendar firstEventArrived = Calendar.getInstance();
		firstEventArrived.add(Calendar.MINUTE, -30);
		Event latestEvent = Event.builder().firstEventArrived(firstEventArrived)
				                           .errorSource(errorSource)
				                           .id(14l).build();
		when(mockedEventService.getLatestEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		when(mockedEventLifeService.getCountByEventWhereStatusIsWaitingForOthers(latestEvent)).thenReturn(2);
		EventLife savedEventLife2 = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife2);
		//    for mockedWorkflowMachineService
		doNothing().when(mockedWorkflowMachineService).startIt(latestEvent);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow());
		verify(mockedEventService, times(1)).getLatestEventByWorkflow(event.getErrorSource().getWorkflow());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(latestEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-1, captorEventLife.getValue().getOrder().intValue());
		verify(mockedEventLifeService, times(1)).getCountByEventWhereStatusIsWaitingForOthers(latestEvent);
		
		verify(mockedWorkflowMachineService, times(1)).startIt(latestEvent);

		verifyNoMoreInteractions(mockedEventService, mockedWorkflowMachineService, mockedEventLifeService, mockedErrorHandler);
	}


	// successful process
	//    - more events are needed
	//    - latest event not null
	//    - the event that arrived is in the timeframe (workflow.multipleEventsTimeframe) -> for example 3 NullPointerExcpetions have to arrive in one hour to start the workflow; the event is in this one hour timeframe
	//                first event arrived 30 min ago and the multipleEventsTimeframe is 60min
	//                3 events need to start the workflow (multipleEventsCnt) but the current one is the 4th one
	//    - cnt > multipleEventsCnt
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_latesetEventNotNull_eventInTimeFrame_biggerThanMultipleEventsCnt() throws ReactionWorkflowException {
		Workflow workflow = Workflow.builder().multipleEventsCnt(3)
                                                    .multipleEventsTimeframe(1*60*60).build();
		ErrorSource errorSource = ErrorSource.builder().workflow(workflow ).build();
		Event event = Event.builder().errorSource(errorSource).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().id(12l).build();
		when(mockedEventService.getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestFinishedEvent);
		Calendar firstEventArrived = Calendar.getInstance();
		firstEventArrived.add(Calendar.MINUTE, -30);
		Event latestEvent = Event.builder().firstEventArrived(firstEventArrived)
				                           .errorSource(errorSource)
				                           .id(14l).build();
		when(mockedEventService.getLatestEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestEvent);
		Event savedEvent = Event.builder().id(11l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		when(mockedEventLifeService.getCountByEventWhereStatusIsWaitingForOthers(latestEvent)).thenReturn(3);
		EventLife savedEventLife2 = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife2);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow());
		verify(mockedEventService, times(1)).getLatestEventByWorkflow(event.getErrorSource().getWorkflow());
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService, times(1)).save(captorEvent.capture());
		assertNull(captorEvent.getValue().getId());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(savedEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-1, captorEventLife.getValue().getOrder().intValue());
		verify(mockedEventLifeService, times(1)).getCountByEventWhereStatusIsWaitingForOthers(latestEvent);
		
		verifyNoMoreInteractions(mockedEventService, mockedWorkflowMachineService, mockedEventLifeService, mockedErrorHandler);
	}

	
	// successful process
	//    - more events are needed
	//    - latest event not null
	//    - the event that arrived is in the timeframe (workflow.multipleEventsTimeframe) -> for example 3 NullPointerExcpetions have to arrive in one hour to start the workflow; the event is in this one hour timeframe
	//                first event arrived 30 min ago and the multipleEventsTimeframe is 60min
	//                4 events need to start the workflow (multipleEventsCnt) and so far we have 2 events
	//    - cnt > multipleEventsCnt
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_latesetEventNotNull_eventInTimeFrame_notEnoughEventYet() throws ReactionWorkflowException {
		Workflow workflow = Workflow.builder().multipleEventsCnt(4)
                                                    .multipleEventsTimeframe(1*60*60).build();
		ErrorSource errorSource = ErrorSource.builder().workflow(workflow ).build();
		Event event = Event.builder().errorSource(errorSource).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().id(12l).build();
		when(mockedEventService.getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestFinishedEvent);
		Calendar firstEventArrived = Calendar.getInstance();
		firstEventArrived.add(Calendar.MINUTE, -30);
		Event latestEvent = Event.builder().firstEventArrived(firstEventArrived)
				                           .errorSource(errorSource)
				                           .id(14l).build();
		when(mockedEventService.getLatestEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		when(mockedEventLifeService.getCountByEventWhereStatusIsWaitingForOthers(latestEvent)).thenReturn(2);
		EventLife savedEventLife2 = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife2);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow());
		verify(mockedEventService, times(1)).getLatestEventByWorkflow(event.getErrorSource().getWorkflow());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(latestEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-1, captorEventLife.getValue().getOrder().intValue());
		verify(mockedEventLifeService, times(1)).getCountByEventWhereStatusIsWaitingForOthers(latestEvent);
		
		verifyNoMoreInteractions(mockedEventService, mockedWorkflowMachineService, mockedEventLifeService, mockedErrorHandler);
	}

	
	// successful process
	//    - more events are needed
	//    - latest event not null
	//    - the event that arrived is inoutside the timeframe (workflow.multipleEventsTimeframe) -> for example 3 NullPointerExcpetions have to arrive in one hour to start the workflow; the event is outside this one hour timeframe
	//                first event arrived 90 min ago and the multipleEventsTimeframe is 60min
	//    - cnt > multipleEventsCnt
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_latesetEventNotNull_eventOutsideTimeFrame() throws ReactionWorkflowException {
		Workflow workflow = Workflow.builder().multipleEventsCnt(3)
                                                    .multipleEventsTimeframe(1*60*60).build();
		ErrorSource errorSource = ErrorSource.builder().workflow(workflow ).build();
		Event event = Event.builder().errorSource(errorSource).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().id(12l).build();
		when(mockedEventService.getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestFinishedEvent);
		Calendar firstEventArrived = Calendar.getInstance();
		firstEventArrived.add(Calendar.MINUTE, -90);
		Event latestEvent = Event.builder().firstEventArrived(firstEventArrived)
				                           .errorSource(errorSource)
				                           .id(14l).build();
		when(mockedEventService.getLatestEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestEvent);
		Event savedEvent = Event.builder().id(11l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		EventLife savedEventLife2 = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife2);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow());
		verify(mockedEventService, times(1)).getLatestEventByWorkflow(event.getErrorSource().getWorkflow());
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService, times(1)).save(captorEvent.capture());
		assertNull(captorEvent.getValue().getId());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(savedEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-1, captorEventLife.getValue().getOrder().intValue());
		
		verifyNoMoreInteractions(mockedEventService, mockedWorkflowMachineService, mockedEventLifeService, mockedErrorHandler);
	}
	
	
	// successful process
	//    - more events are needed
	//    - latest event not null
	//    - the event that arrived is in the timeframe (workflow.multipleEventsTimeframe) -> for example 3 NullPointerExcpetions have to arrive in one hour to start the workflow; the event is in this one hour timeframe
	//                first event arrived 30 min ago and the multipleEventsTimeframe is 60min
	//                3 events need to start the workflow (multipleEventsCnt) and so far we have 2 events
	//    - equal to count => workflow sould to start but
	//    - another same workflow was started recently (it was started 40 min ago) and the timeBetweenExecutions is 70 min
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_latesetEventNotNull_eventInTimeFrame_equalToMultipleEventsCnt_sameWorkflowIsStarted() throws ReactionWorkflowException {
		Workflow workflow = Workflow.builder().multipleEventsCnt(3)
                                              .multipleEventsTimeframe(1*60*60)
                                              .timeBetweenExecutions(70 * 60).build();
		ErrorSource errorSource = ErrorSource.builder().workflow(workflow ).build();
		Event event = Event.builder().errorSource(errorSource).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Calendar endDate = Calendar.getInstance();
		endDate.add(Calendar.MINUTE, -40);;
		Event latestFinishedEvent = Event.builder().endDate(endDate).build();
		when(mockedEventService.getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestFinishedEvent);
		Calendar firstEventArrived = Calendar.getInstance();
		firstEventArrived.add(Calendar.MINUTE, -30);
		Event latestEvent = Event.builder().firstEventArrived(firstEventArrived)
				                           .errorSource(errorSource)
				                           .id(14l).build();
		when(mockedEventService.getLatestEventByWorkflow(event.getErrorSource().getWorkflow())).thenReturn(latestEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		when(mockedEventLifeService.getCountByEventWhereStatusIsWaitingForOthers(latestEvent)).thenReturn(2);
		EventLife savedEventLife2 = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife2);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestFinishedEventByWorkflow(event.getErrorSource().getWorkflow());
		verify(mockedEventService, times(1)).getLatestEventByWorkflow(event.getErrorSource().getWorkflow());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(latestEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-1, captorEventLife.getValue().getOrder().intValue());
		verify(mockedEventLifeService, times(1)).getCountByEventWhereStatusIsWaitingForOthers(latestEvent);
		
		verifyNoMoreInteractions(mockedEventService, mockedWorkflowMachineService, mockedEventLifeService, mockedErrorHandler);
	}
	
	
	@Configuration
    @Import(DefaultEventMachineService.class)
    static class Config {
    }
	
}
