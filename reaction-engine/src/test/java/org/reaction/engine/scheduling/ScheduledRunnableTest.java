package org.reaction.engine.scheduling;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.domain.ScheduledExecutionFlow;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledEventService;
import org.reaction.engine.persistence.service.ScheduledExecutionFlowService;
import org.reaction.engine.service.ExecutionFlowMachineService;
import org.reaction.engine.utils.ErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
//@ContextConfiguration(locations="classpath:applicationContext-test.xml")
//@ActiveProfiles("threadPool")
public class ScheduledRunnableTest {

	
	@Autowired
	private ScheduledRunnable instance;
	@MockBean
	private ScheduledExecutionFlowService mockedScheduledExecutionFlowService;
	@MockBean
	private EventService mockedEventService;
	@MockBean
	private ExecutionFlowMachineService mockedExecutionFlowMachineService;
	@MockBean
	private ErrorHandler mockedErrorHandler;
	@MockBean
	private Scheduler mockedScheduler;
	
	
	@Test
	public void testRun_successful_byScheduler() throws ReactionExecutionFlowException {
		// cron expression : every Monday at 22:00
		ScheduledExecutionFlow scheduledExecutionFlow = ScheduledExecutionFlow.builder().id(0l)
																						.cronExpression("0 0 22 ? * MON")
																						.scheduledAlready(false).build();
		ExecutionFlow executionFlow = ExecutionFlow.builder().build();
		Event event = Event.builder().scheduledExecutionFlow(scheduledExecutionFlow)
                                     .executionFlow(executionFlow)
                                     .initiatedBy(EventInitiatorEnum.BY_SCHEDULER).build();
		instance.setEvent(event);
		
		// creating the expectations in mocks
		//    for mockedScheduledExecutionFlowService
		when(mockedScheduledExecutionFlowService.getScheduledExecutionFlow(event.getScheduledExecutionFlow().getId())).thenReturn(scheduledExecutionFlow);
		
		.isScheduledEventExecuted(...)
		
		when(mockedScheduledEventService.isTaskExecuted(instance.scheduledEvent)).thenReturn(false);
		when(mockedScheduledEventService.save(instance.scheduledEvent)).thenReturn(null);
		ScheduledEvent storedscheduledEvent = ScheduledEvent.builder().build();
		when(mockedScheduledEventService.save(any(ScheduledEvent.class))).thenReturn(storedscheduledEvent);
		
		Event savedEvent = Event.builder().build();
		when(mockedEventService.save(any(Event.class))).thenReturn(savedEvent);
		
		doNothing().when(mockedExecutionFlowMachineService).startIt(storedscheduledEvent.getEvent());
		
		// call the method to be tested
		instance.run();
		
		// check & verify
		verify(mockedScheduledEventService,times(1)).isTaskExecuted(instance.scheduledEvent);
		
		ArgumentCaptor<ScheduledEvent> captorScheduledEvent = ArgumentCaptor.forClass(ScheduledEvent.class);
		verify(mockedScheduledEventService,times(2)).save(captorScheduledEvent.capture());
		List<ScheduledEvent> scheduledEvents = captorScheduledEvent.getAllValues();
		//    first save
		assertEquals(true, scheduledEvents.get(0).getIsStarted());
		//    second save
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		assertEquals("2017-02-06T22:00:00.000+0100", dateFormat.format(scheduledEvents.get(1).getScheduledStartDate().getTime())) ;
		assertEquals(false, scheduledEvents.get(1).getIsStarted());
		assertEquals(savedEvent, scheduledEvents.get(1).getEvent());
		
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService,times(1)).save(captorEvent.capture());
		assertFalse(captorEvent.getValue().getIdentifier().isEmpty());
		assertEquals(EventInitiatorEnum.BY_SCHEDULER, captorEvent.getValue().getInitiatedBy());
		assertEquals(EventStatusEnum.SCHEDULED, captorEvent.getValue().getStatus());
		assertEquals(executionFlow, captorEvent.getValue().getExecutionFlow());
		assertEquals(instance.scheduledEvent.getEvent().getScheduledExecutionFlow(), captorEvent.getValue().getScheduledExecutionFlow());
		
		verify(mockedExecutionFlowMachineService, times(1)).startIt(any(Event.class));
		
		verify(mockedScheduler, times(1)).schedule(any());
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedErrorHandler, mockedScheduledEventService, mockedScheduler);
	}

	
	@Test
	public void testRun_successful_notByScheduler() throws ReactionExecutionFlowException {
		// cron expression : every Monday at 22:00
		ScheduledExecutionFlow scheduledExecutionFlow = ScheduledExecutionFlow.builder().cronExpression("0 0 22 ? * MON").build();
		ExecutionFlow executionFlow = ExecutionFlow.builder().build();
		Event event = Event.builder().scheduledExecutionFlow(scheduledExecutionFlow)
                                     .executionFlow(executionFlow)
                                     .initiatedBy(EventInitiatorEnum.BY_LOG).build();
		instance.scheduledEvent.setEvent(event);
		
		when(mockedScheduledEventService.isTaskExecuted(instance.scheduledEvent)).thenReturn(false);
		when(mockedScheduledEventService.save(instance.scheduledEvent)).thenReturn(null);

		doNothing().when(mockedExecutionFlowMachineService).startIt(instance.scheduledEvent.getEvent());
		
		// call the method to be tested
		instance.run();
		
		// check & verify
		verify(mockedScheduledEventService,times(1)).isTaskExecuted(instance.scheduledEvent);
		
		ArgumentCaptor<ScheduledEvent> captorScheduledEvent = ArgumentCaptor.forClass(ScheduledEvent.class);
		verify(mockedScheduledEventService,times(1)).save(captorScheduledEvent.capture());
		assertEquals(true, captorScheduledEvent.getValue().getIsStarted());
		
		verify(mockedExecutionFlowMachineService, times(1)).startIt(any(Event.class));
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedErrorHandler, mockedScheduledEventService, mockedScheduler);
	}

	
	@Test
	public void testRun_successful_alreadyExcuted() throws ReactionExecutionFlowException {
		when(mockedScheduledEventService.isTaskExecuted(instance.scheduledEvent)).thenReturn(true);

		// call the method to be tested
		instance.run();
		
		// check & verify
		verify(mockedScheduledEventService,times(1)).isTaskExecuted(instance.scheduledEvent);
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedErrorHandler, mockedScheduledEventService, mockedScheduler);
	}
	
	
	@Configuration
	@Import(ScheduledRunnable.class)
	static class Config {
		@Bean
		public ScheduledEvent scheduledEvent() {
			return ScheduledEvent.builder().build();
		}
		@Bean
		public Date date() {
			return new GregorianCalendar(2017, Calendar.JANUARY, 30, 22, 10, 0).getTime();
		}
	}
}
