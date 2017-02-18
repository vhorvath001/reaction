package org.reaction.engine.scheduling;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.reaction.common.contants.EventTypeEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.domain.ScheduledTask;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledTaskService;
import org.reaction.engine.service.ExecutionFlowMachineService;
import org.reaction.engine.utils.ErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
public class ScheduledRunnableTest {

	
	@Autowired
	private ScheduledRunnable instance;
	@MockBean
	private ScheduledTaskService mockedScheduledTaskService;
	@MockBean
	private EventService mockedEventService;
	@MockBean
	private ExecutionFlowMachineService mockedExecutionFlowMachineService;
	@MockBean
	private ErrorHandler mockedErrorHandler;
	
	
	@Test
	public void testRun_successful() throws ReactionExecutionFlowException {
		// cron expression : every Monday at 22:00
		ScheduledEvent scheduledEvent = ScheduledEvent.builder().cronExpression("0 0 22 ? * MON").build();
		ExecutionFlow executionFlow = ExecutionFlow.builder().build();
		Event event = Event.builder().scheduledEvent(scheduledEvent)
                                     .executionFlow(executionFlow).build();
		instance.scheduledTask.setEvent(event);
		
		when(mockedScheduledTaskService.isTaskExecuted(instance.scheduledTask)).thenReturn(false);
		when(mockedScheduledTaskService.save(instance.scheduledTask)).thenReturn(null);
		ScheduledTask storedScheduledTask = ScheduledTask.builder().build();
		when(mockedScheduledTaskService.save(any(ScheduledTask.class))).thenReturn(storedScheduledTask);
		
		Event savedEvent = Event.builder().build();
		when(mockedEventService.save(any(Event.class))).thenReturn(savedEvent);
		
		doNothing().when(mockedExecutionFlowMachineService).startIt(storedScheduledTask.getEvent());
		
		// call the method to be tested
		instance.run();
		
		// check & verify
		verify(mockedScheduledTaskService,times(1)).isTaskExecuted(instance.scheduledTask);
		
		ArgumentCaptor<ScheduledTask> captorScheduledTask = ArgumentCaptor.forClass(ScheduledTask.class);
		verify(mockedScheduledTaskService,times(2)).save(captorScheduledTask.capture());
		List<ScheduledTask> scheduledTasks = captorScheduledTask.getAllValues();
		//    first save
		assertEquals(true, scheduledTasks.get(0).getIsStarted());
		//    second save
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		assertEquals("2017-02-06T22:00:00.000+0100", dateFormat.format(scheduledTasks.get(1).getScheduledStartDate().getTime())) ;
		assertEquals(false, scheduledTasks.get(1).getIsStarted());
		assertEquals(savedEvent, scheduledTasks.get(1).getEvent());
		
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService,times(1)).save(captorEvent.capture());
		assertFalse(captorEvent.getValue().getIdentifier().isEmpty());
		assertEquals(EventTypeEnum.SCHEDULED, captorEvent.getValue().getEventType());
		assertEquals(executionFlow, captorEvent.getValue().getExecutionFlow());
		assertEquals(instance.scheduledTask.getEvent().getScheduledEvent(), captorEvent.getValue().getScheduledEvent());
		
		verify(mockedExecutionFlowMachineService, times(1)).startIt(any(Event.class));
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedErrorHandler, mockedScheduledTaskService);
	}

	
	@Test
	public void testRun_successful_alreadyExcuted() throws ReactionExecutionFlowException {
		when(mockedScheduledTaskService.isTaskExecuted(instance.scheduledTask)).thenReturn(true);

		// call the method to be tested
		instance.run();
		
		// check & verify
		verify(mockedScheduledTaskService,times(1)).isTaskExecuted(instance.scheduledTask);
		
		verifyNoMoreInteractions(mockedEventService, mockedExecutionFlowMachineService, mockedErrorHandler, mockedScheduledTaskService);
	}
	
	
	@Configuration
	@Import(ScheduledRunnable.class)
	static class Config {
		@Bean
		public ScheduledTask scheduledTask() {
			return ScheduledTask.builder().build();
		}
		@Bean
		public Date date() {
			return new GregorianCalendar(2017, Calendar.JANUARY, 30, 22, 10, 0).getTime();
		}
	}
}
