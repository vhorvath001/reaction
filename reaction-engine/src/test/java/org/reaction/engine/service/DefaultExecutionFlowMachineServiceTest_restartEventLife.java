package org.reaction.engine.service;

import static org.junit.Assert.*;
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
public class DefaultExecutionFlowMachineServiceTest_restartEventLife {

	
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

	
	@Test
	public void testRestartEventLife() throws ReactionExecutionFlowException {
		Event event = Event.builder().endDate(Calendar.getInstance())
									 .status(EventStatusEnum.FAILED).build();
		EventLife eventLife = EventLife.builder().event(event )
												 .order(4)
												 .task(mockedCommand).build();
		String user = "ric.flair";
		
		// call the method to be tested
		instance.restartEventLife(eventLife, user );
		
		// check & verify
		ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
		verify(mockedEventService,times(1)).save(captorEvent.capture());
		assertEquals(EventStatusEnum.STARTED, captorEvent.getValue().getStatus());
		assertNull(captorEvent.getValue().getEndDate());
		
		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(2)).save(captorEventLife.capture());
		List<EventLife> eventLifeRecs = captorEventLife.getAllValues();
		//    first save
		assertEquals(EventStatusEnum.FAILED_AND_RESTARTED, eventLifeRecs.get(0).getEventStatus());
		assertEquals(user, eventLifeRecs.get(0).getByWhom());
		//    second save
		assertEquals(EventStatusEnum.STARTED, eventLifeRecs.get(1).getEventStatus());
		assertEquals(eventLife.getOrder() + 1, eventLifeRecs.get(1).getOrder().intValue());
		assertEquals(mockedCommand, eventLifeRecs.get(1).getTask());
		
		verify(mockedCommand, times(1)).execute( any());
		
		verifyNoMoreInteractions(mockedEventService, mockedEventLifeService, mockedCommand);
	}
	
	
	@After
	public void clearMocks() {
		Mockito.reset(mockedEventService);
		Mockito.reset(mockedEventLifeService);
		Mockito.reset(mockedCommand);
	}

	
	@Configuration
    @Import(DefaultExecutionFlowMachineService.class)
    static class Config {
    }

}
