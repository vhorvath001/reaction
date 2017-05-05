package org.reaction.engine.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Calendar;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.exception.ReactionExecutionFlowException;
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
	private ExecutionFlowMachineService mockedExecutionFlowMachineService;
	@MockBean
	private EventLifeService mockedEventLifeService;
	@MockBean
	private ErrorHandler mockedErrorHandler;

	
	// successful process
	//    - one event is needed
	//    - the same executionFlow is not started
	//    - the end date of the latestEvent is not null
	@Test
	public void testProcessEvent_successful_oneEventNeeded_sameExecutionFlowNotStarted() throws ReactionExecutionFlowException {
		ExecutionFlow executionFlow = ExecutionFlow.builder().multipleEventsCnt(null).build();
		ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector).build(); 
		// creating the expectations in mocks
		//    for mockedEventService
		Calendar endDate = Calendar.getInstance();
		endDate.add(Calendar.HOUR_OF_DAY, -2);
		Event latestFinishedEvent = Event.builder().endDate(endDate).build();
		when(mockedEventService.getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestFinishedEvent);
		Event latestEvent = Event.builder().build();
		when(mockedEventService.getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestEvent);
		//    for mockedExecutionFlowMachineService
		doNothing().when(mockedExecutionFlowMachineService).startIt(event);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedExecutionFlowMachineService, times(1)).startIt(event);
		verify(mockedEventService, times(1)).getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		verify(mockedEventService, times(1)).getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedEventLifeService, mockedErrorHandler);
	}
	
	
	// successful process
	//    - one event is needed
	//    - the same executionFlow is not started
	//    - the end date of the latestEvent is null
	@Test
	public void testProcessEvent_successful_oneEventNeeded_sameExecutionFlowNotStarted2() throws ReactionExecutionFlowException {
		ExecutionFlow executionFlow = ExecutionFlow.builder().multipleEventsCnt(null).build();
		ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector).build(); 
		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().endDate(null).build();
		when(mockedEventService.getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestFinishedEvent);
		Event latestEvent = Event.builder().build();
		when(mockedEventService.getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestEvent);
		//    for mockedExecutionFlowMachineService
		doNothing().when(mockedExecutionFlowMachineService).startIt(event);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedExecutionFlowMachineService, times(1)).startIt(event);
		verify(mockedEventService, times(1)).getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		verify(mockedEventService, times(1)).getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedEventLifeService, mockedErrorHandler);
	}

	
	// successful process
	//    - one event is needed
	//    - the same executionFlow is started recently
	@Test
	public void testProcessEvent_successful_oneEventNeeded_sameExecutionFlowIsStarted() throws ReactionExecutionFlowException {
		ExecutionFlow executionFlow = ExecutionFlow.builder().multipleEventsCnt(null)
				                              .timeBetweenExecutions(2 * 60 * 60).build();
		ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Calendar endDate = Calendar.getInstance();
		endDate.add(Calendar.HOUR_OF_DAY, -1);
		Event latestFinishedEvent = Event.builder().endDate(endDate).build();
		when(mockedEventService.getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestFinishedEvent);
		Event latestEvent = Event.builder().build();
		when(mockedEventService.getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestEvent);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		verify(mockedEventService, times(1)).getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());

		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedEventLifeService, mockedErrorHandler);
	}

	
	// successful process
	//    - more events are needed
	//    - there isn't latest event yet	
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_noLatesetEventYet() throws ReactionExecutionFlowException {
		ExecutionFlow executionFlow = ExecutionFlow.builder().multipleEventsCnt(2).build();
		ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().build();
		when(mockedEventService.getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestFinishedEvent);
		when(mockedEventService.getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(null);
		Event savedEvent = Event.builder().id(11l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		verify(mockedEventService, times(1)).getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService, times(1)).save(captorEvent.capture());
		assertNotNull(captorEvent.getValue().getFirstEventArrived());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEvent.getValue().getStatus());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(savedEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-3, captorEventLife.getValue().getOrder().intValue());

		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedEventLifeService, mockedErrorHandler);
	}
	
	
	// successful process
	//    - more events are needed
	//    - latest event not null
	//    - the event that arrived is in the timeframe (executionFlow.multipleEventsTimeframe) -> for example 3 NullPointerExcpetions have to arrive in one hour to start the executionFlow; the event is in this one hour timeframe
	//                first event arrived 30 min ago and the multipleEventsTimeframe is 60min
	//                3 events need to start the executionFlow (multipleEventsCnt) and so far we have 2 events
	//    - equal to count => executionFlow has to start
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_latesetEventNotNull_eventInTimeFrame_equalToMultipleEventsCnt() throws ReactionExecutionFlowException {
		ExecutionFlow executionFlow = ExecutionFlow.builder().multipleEventsCnt(3)
                                                    .multipleEventsTimeframe(1*60*60).build();
		ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().build();
		when(mockedEventService.getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestFinishedEvent);
		Calendar firstEventArrived = Calendar.getInstance();
		firstEventArrived.add(Calendar.MINUTE, -30);
		Event latestEvent = Event.builder().firstEventArrived(firstEventArrived)
				                           .errorDetector(errorDetector)
				                           .id(14l).build();
		when(mockedEventService.getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		when(mockedEventLifeService.getCountByEventAndEventStatus(latestEvent, EventStatusEnum.WAITING_FOR_OTHERS)).thenReturn(2);
		EventLife savedEventLife2 = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife2);
		//    for mockedExecutionFlowMachineService
		doNothing().when(mockedExecutionFlowMachineService).startIt(latestEvent);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		verify(mockedEventService, times(1)).getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(latestEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-3, captorEventLife.getValue().getOrder().intValue());
		verify(mockedEventLifeService, times(1)).getCountByEventAndEventStatus(latestEvent, EventStatusEnum.WAITING_FOR_OTHERS);
		
		verify(mockedExecutionFlowMachineService, times(1)).startIt(latestEvent);

		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedEventLifeService, mockedErrorHandler);
	}


	// successful process
	//    - more events are needed
	//    - latest event not null
	//    - the event that arrived is in the timeframe (executionFlow.multipleEventsTimeframe) -> for example 3 NullPointerExcpetions have to arrive in one hour to start the executionFlow; the event is in this one hour timeframe
	//                first event arrived 30 min ago and the multipleEventsTimeframe is 60min
	//                3 events need to start the executionFlow (multipleEventsCnt) but the current one is the 4th one
	//    - cnt > multipleEventsCnt
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_latesetEventNotNull_eventInTimeFrame_biggerThanMultipleEventsCnt() throws ReactionExecutionFlowException {
		ExecutionFlow executionFlow = ExecutionFlow.builder().multipleEventsCnt(3)
                                                    .multipleEventsTimeframe(1*60*60).build();
		ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().id(12l).build();
		when(mockedEventService.getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestFinishedEvent);
		Calendar firstEventArrived = Calendar.getInstance();
		firstEventArrived.add(Calendar.MINUTE, -30);
		Event latestEvent = Event.builder().firstEventArrived(firstEventArrived)
				                           .errorDetector(errorDetector)
				                           .id(14l).build();
		when(mockedEventService.getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestEvent);
		Event savedEvent = Event.builder().id(11l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		when(mockedEventLifeService.getCountByEventAndEventStatus(latestEvent, EventStatusEnum.WAITING_FOR_OTHERS)).thenReturn(3);
		EventLife savedEventLife2 = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife2);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		verify(mockedEventService, times(1)).getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService, times(1)).save(captorEvent.capture());
		assertNull(captorEvent.getValue().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEvent.getValue().getStatus());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(savedEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-3, captorEventLife.getValue().getOrder().intValue());
		verify(mockedEventLifeService, times(1)).getCountByEventAndEventStatus(latestEvent, EventStatusEnum.WAITING_FOR_OTHERS);
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedEventLifeService, mockedErrorHandler);
	}

	
	// successful process
	//    - more events are needed
	//    - latest event not null
	//    - the event that arrived is in the timeframe (executionFlow.multipleEventsTimeframe) -> for example 3 NullPointerExcpetions have to arrive in one hour to start the executionFlow; the event is in this one hour timeframe
	//                first event arrived 30 min ago and the multipleEventsTimeframe is 60min
	//                4 events need to start the executionFlow (multipleEventsCnt) and so far we have 2 events
	//    - cnt > multipleEventsCnt
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_latesetEventNotNull_eventInTimeFrame_notEnoughEventYet() throws ReactionExecutionFlowException {
		ExecutionFlow executionFlow = ExecutionFlow.builder().multipleEventsCnt(4)
                                                    .multipleEventsTimeframe(1*60*60).build();
		ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().id(12l).build();
		when(mockedEventService.getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestFinishedEvent);
		Calendar firstEventArrived = Calendar.getInstance();
		firstEventArrived.add(Calendar.MINUTE, -30);
		Event latestEvent = Event.builder().firstEventArrived(firstEventArrived)
				                           .errorDetector(errorDetector)
				                           .id(14l).build();
		when(mockedEventService.getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		when(mockedEventLifeService.getCountByEventAndEventStatus(latestEvent, EventStatusEnum.WAITING_FOR_OTHERS)).thenReturn(2);
		EventLife savedEventLife2 = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife2);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		verify(mockedEventService, times(1)).getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(latestEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-3, captorEventLife.getValue().getOrder().intValue());
		verify(mockedEventLifeService, times(1)).getCountByEventAndEventStatus(latestEvent, EventStatusEnum.WAITING_FOR_OTHERS);
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedEventLifeService, mockedErrorHandler);
	}

	
	// successful process
	//    - more events are needed
	//    - latest event not null
	//    - the event that arrived is inoutside the timeframe (executionFlow.multipleEventsTimeframe) -> for example 3 NullPointerExcpetions have to arrive in one hour to start the executionFlow; the event is outside this one hour timeframe
	//                first event arrived 90 min ago and the multipleEventsTimeframe is 60min
	//    - cnt > multipleEventsCnt
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_latesetEventNotNull_eventOutsideTimeFrame() throws ReactionExecutionFlowException {
		ExecutionFlow executionFlow = ExecutionFlow.builder().multipleEventsCnt(3)
                                                    .multipleEventsTimeframe(1*60*60).build();
		ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Event latestFinishedEvent = Event.builder().id(12l).build();
		when(mockedEventService.getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestFinishedEvent);
		Calendar firstEventArrived = Calendar.getInstance();
		firstEventArrived.add(Calendar.MINUTE, -90);
		Event latestEvent = Event.builder().firstEventArrived(firstEventArrived)
				                           .errorDetector(errorDetector)
				                           .id(14l).build();
		when(mockedEventService.getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestEvent);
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
		verify(mockedEventService, times(1)).getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		verify(mockedEventService, times(1)).getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService, times(1)).save(captorEvent.capture());
		assertNull(captorEvent.getValue().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEvent.getValue().getStatus());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(savedEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-3, captorEventLife.getValue().getOrder().intValue());
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedEventLifeService, mockedErrorHandler);
	}
	
	
	// successful process
	//    - more events are needed
	//    - latest event not null
	//    - the event that arrived is in the timeframe (executionFlow.multipleEventsTimeframe) -> for example 3 NullPointerExcpetions have to arrive in one hour to start the executionFlow; the event is in this one hour timeframe
	//                first event arrived 30 min ago and the multipleEventsTimeframe is 60min
	//                3 events need to start the executionFlow (multipleEventsCnt) and so far we have 2 events
	//    - equal to count => executionFlow sould to start but
	//    - another same executionFlow was started recently (it was started 40 min ago) and the timeBetweenExecutions is 70 min
	@Test
	public void testProcessEvent_successful_moreEventsNeeded_latesetEventNotNull_eventInTimeFrame_equalToMultipleEventsCnt_sameExecutionFlowIsStarted() throws ReactionExecutionFlowException {
		ExecutionFlow executionFlow = ExecutionFlow.builder().multipleEventsCnt(3)
                                              .multipleEventsTimeframe(1*60*60)
                                              .timeBetweenExecutions(70 * 60).build();
		ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow ).build();
		Event event = Event.builder().errorDetector(errorDetector).build(); 

		// creating the expectations in mocks
		//    for mockedEventService
		Calendar endDate = Calendar.getInstance();
		endDate.add(Calendar.MINUTE, -40);
		Event latestFinishedEvent = Event.builder().endDate(endDate).build();
		when(mockedEventService.getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestFinishedEvent);
		Calendar firstEventArrived = Calendar.getInstance();
		firstEventArrived.add(Calendar.MINUTE, -30);
		Event latestEvent = Event.builder().firstEventArrived(firstEventArrived)
				                           .errorDetector(errorDetector)
				                           .id(14l).build();
		when(mockedEventService.getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow())).thenReturn(latestEvent);
		//    for mockedEventLifeService
		EventLife savedEventLife = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife);
		when(mockedEventLifeService.getCountByEventAndEventStatus(latestEvent, EventStatusEnum.WAITING_FOR_OTHERS)).thenReturn(2);
		EventLife savedEventLife2 = EventLife.builder().build();
		when(mockedEventLifeService.save(any(EventLife.class))).thenReturn(savedEventLife2);

		// call the method to be tested
		instance.processEvent(event);

		// check & verify
		verify(mockedEventService, times(1)).getLatestStartedEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		verify(mockedEventService, times(1)).getLatestWaitingEventByExecutionFlow(event.getErrorDetector().getExecutionFlow());
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService, times(1)).save(captorEvent.capture());
		assertEquals(EventStatusEnum.IGNORED, captorEvent.getValue().getStatus());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertNotNull(captorEventLife.getValue().getDate());
		assertEquals(latestEvent.getId(), captorEventLife.getValue().getEvent().getId());
		assertEquals(EventStatusEnum.WAITING_FOR_OTHERS, captorEventLife.getValue().getEventStatus());
		assertEquals(-3, captorEventLife.getValue().getOrder().intValue());
		verify(mockedEventLifeService, times(1)).getCountByEventAndEventStatus(latestEvent, EventStatusEnum.WAITING_FOR_OTHERS);
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedEventLifeService, mockedErrorHandler);
	}
	
	
	@Configuration
    @Import(DefaultEventMachineService.class)
    static class Config {
    }
	
}
