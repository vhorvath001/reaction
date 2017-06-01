package org.reaction.engine.utils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.util.Calendar;
import java.util.Locale;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.engine.mail.ErrorMailBuilder;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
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
    public JavaMailSender emailSender;

	
	@Override
	public void handleError(Event event, Throwable t) {
		sendErrorMail(event, t.getMessage());

		// if the event hasn't been saved yet then save it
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


	private void sendErrorMail(Event event, String exceptionText) {
		// if sending mail at error is set then send the mail
		ExecutionFlow executionFlow = event.getErrorDetector() != null ? event.getErrorDetector().getExecutionFlow() : event.getExecutionFlow();
		if (executionFlow.getErrorMailSendingActive()) {
			if (executionFlow.getErrorMailSendingRecipients() != null && executionFlow.getErrorMailSendingRecipients().size() > 0) {
				String subject = "Unknown error occured when executing the executin flow '" + executionFlow.getName() + "'!";
				String from = "Reaction-admin@NOREPLY.com";
				String[] recipients = null;
				try {
					recipients = executionFlow.getErrorMailSendingRecipients().toArray(new String[0]);
					// setting the values for the template
			        final Context context = new Context(Locale.UK);
			        context.setVariable("exceptionText", exceptionText);
			        context.setVariable("executinFlow", executionFlow);
			        context.setVariable("event", event);
			        // building the message
					MimeMessage mimeMessage = ErrorMailBuilder.INSTANCE.subject(subject)
					                                                   .mimeMessage( this.emailSender.createMimeMessage() )
					                                                   .from(from)
					                                                   .context(context)
					                                                   .emailTemplate("unknownErrorMailTemplate")
					                                                   .to(recipients).build();
					// send it
			        this.emailSender.send(mimeMessage);
				} catch(Exception e) {
					LOGGER.error("While sending the following mail an exception occurred!\n\tSubject:{}\n\tTo:{}\n\tEvent:{}", subject, recipients, event);
					LOGGER.error("",e);
				}
			} else {
				LOGGER.warn("An email should be sent in case of error but no recipients are specified for the execution flow '{}'", executionFlow.getName());
			}
		}
	}
}
