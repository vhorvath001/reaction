package org.reaction.engine.scheduling;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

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
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ScheduledTaskService;
import org.reaction.engine.service.WorkflowMachineService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringRunner.class)
public class ScheduledRunnableTest {

	
	private ScheduledRunnable instance;
	@MockBean
	private ScheduledTaskService mockedScheduledTaskService;
	@MockBean
	private EventService mockedEventService;
	@MockBean
	private WorkflowMachineService mockedWorkflowMachineService;
	
	@Test
	public void testRun_successful() {
		ScheduledEvent scheduledEvent = ScheduledEvent.builder().cronExpression("????ss").build();
		Workflow workflow = Workflow.builder().build();
		Event event = Event.builder().scheduledEvent(scheduledEvent)
                                     .workflow(workflow).build();
		instance.scheduledTask.setEvent(event);
		
		when(mockedScheduledTaskService.isTaskExecuted(instance.scheduledTask)).thenReturn(false);
		when(mockedScheduledTaskService.save(instance.scheduledTask)).thenReturn(null);
		ScheduledTask storedScheduledTask = ScheduledTask.builder().build();
		when(mockedScheduledTaskService.save(any(ScheduledTask.class)).thenReturn(storedScheduledTask);
		
		Event savedEvent;
		when(mockedEventService.save(any(Event.class))).thenReturn(savedEvent);
		
		doNothing().when(mockedWorkflowMachineService).startIt(storedScheduledTask.getEvent());
		
		// call the method to be tested
		instance.run();
		
		// check & verify
		verify(mockedScheduledTaskService,times(1)).isTaskExecuted(instance.scheduledTask);
		
		ArgumentCaptor<ScheduledTask> captorScheduledTask = ArgumentCaptor.forClass(ScheduledTask.class);
		verify(mockedScheduledTaskService,times(2)).save(captorScheduledTask.capture());
		List<ScheduledTask> scheduledTasks = captorScheduledTask.getAllValues()
		//    first save
		assertEquals(true, scheduledTasks.get(0).getIsStarted());
		//    second save
		assertEquals(, scheduledTasks.get(1).getScheduledStartDate());
		assertEquals(true, scheduledTasks.get(1).getIsStarted());
		assertEquals(savedEvent, scheduledTasks.get(1).getEvent());
		
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService,times(1)).save(captorEvent);
		assertFalse(captorEvent.getValue().getIdentifier().isEmpty());
		assertEquals(EventTypeEnum.SCHEDULED, captorEvent.getValue().getEventType());
		assertEquals(workflow, captorEvent.getValue().getWorkflow());
		assertEquals(instance.scheduledTask.getEvent().getScheduledEvent(), captorEvent.getValue().getScheduledEvent());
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
			return new GregorianCalendar(2014, Calendar.FEBRUARY, 11, 0, 0, 0).getTime();
		}
	}
}
