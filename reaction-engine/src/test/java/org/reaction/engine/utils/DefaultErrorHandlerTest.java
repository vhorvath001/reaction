package org.reaction.engine.utils;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.engine.mail.ReactionMailSender;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ExecutionFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;


@RunWith(SpringRunner.class)
public class DefaultErrorHandlerTest {

	@Autowired
	private DefaultErrorHandler instance;
	
	@MockBean
	private EventService mockedEventService;
	@MockBean
	private EventLifeService mockedEventLifeService;
	@MockBean
	private ReactionMailSender mockedReactionMailSender;
	@MockBean
	private ExecutionFlowService mockedExecutionFlowService;
	
	
	@Test
	public void testHandleError() {
		// creating the expectations in mocks
		//    for mockedEventService		
		Event event = Event.builder().identifier("1").build();
		Event savedEvent = Event.builder().identifier("1")
				                          .id(0l).build();
		when(mockedEventService.save(event)).thenReturn(savedEvent);
		//    for mockedEventService		
		EventLife eventLife = EventLife.builder().build();
		EventLife savedEventLife = EventLife.builder().id(0l).build();
		when(mockedEventLifeService.save(eventLife)).thenReturn(savedEventLife);
		
		// call the method to be tested
		Throwable t = new RuntimeException("Something must have happened!");
		instance.handleError(event, t);
		
		// check & verify
		verify(mockedEventService, times(1)).save(event);

		ArgumentCaptor<EventLife> captorEventLife = ArgumentCaptor.forClass(EventLife.class);
		verify(mockedEventLifeService, times(1)).save(captorEventLife.capture());
		assertEquals(EventStatusEnum.INTERNAL_ERROR, captorEventLife.getValue().getEventStatus());
		assertEquals(savedEvent, captorEventLife.getValue().getEvent());
		StringWriter sw = new StringWriter();
		t.printStackTrace(new PrintWriter(sw));
		assertEquals(sw.toString(), captorEventLife.getValue().getErrorMessage());
		
		verifyNoMoreInteractions(mockedEventService, mockedEventLifeService);
	}
	
	
    @Configuration
    @Import(DefaultErrorHandler.class)
    static class Config {
    }
}
