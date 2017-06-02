package org.reaction.engine.utils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.util.Calendar;
import java.util.Locale;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.transaction.Transactional;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.engine.mail.ErrorMailBuilder;
import org.reaction.engine.mail.ReactionMailSender;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ExecutionFlowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.thymeleaf.context.Context;

public class DefaultErrorHandler implements ErrorHandler {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(DefaultErrorHandler.class);
	
	@Autowired
	private EventService eventService;
	@Autowired
	private EventLifeService eventLifeService;
	@Autowired
	private ReactionMailSender mailSender;
    @Autowired
    private ExecutionFlowService executionFlowService;

	
	@Override
	@Transactional
	public void handleError(Event _event, Throwable t) {
		// setting the values for the mail template
        final Context context = new Context(Locale.UK);
        context.setVariable("exceptionText", t.getMessage());
        ExecutionFlow executionFlow = _event.getErrorDetector() != null ? _event.getErrorDetector().getExecutionFlow() : _event.getExecutionFlow();
        context.setVariable("executionFlow_name", executionFlowService.getExecutionFlow(executionFlow.getId()).getName());
        context.setVariable("event_identifier", _event.getIdentifier());
        // sending the mail
		mailSender.sendMail("Unknown error occured when executing the executin flow!", _event, context, "unknownErrorMailTemplate");

		// if the event hasn't been saved yet then save it
		Event event = eventService.getEventByIdentifier(_event.getIdentifier());
		if (event == null) {
			event = _event;
		}		
		event.setStatus(EventStatusEnum.FAILED);
		event.setEndDate(Calendar.getInstance());
		Event savedEvent = eventService.save(event);
		LOGGER.debug("The following Even is saved: \n{}", savedEvent);
		// adding an INTERNAL_ERROR EventLife at the end
		Calendar now = Calendar.getInstance();
		StringWriter sw = new StringWriter();
		t.printStackTrace(new PrintWriter(sw));
		EventLife eventLife = EventLife.builder()
									   .date(now)
									   .event(savedEvent)
									   .errorMessage(sw.toString())
									   .order(9999)
									   .eventStatus(EventStatusEnum.INTERNAL_ERROR).build();
		eventLife.addToHistory();
		EventLife savedEventLife = eventLifeService.save( eventLife );
		LOGGER.debug("The following EvenLife is saved: \n{}", savedEventLife);
	}


}
