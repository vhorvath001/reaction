package org.reaction.engine.errors;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.engine.auth.AuthQuery;
import org.reaction.engine.mail.ReactionMailSender;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.persistence.service.ExecutionFlowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;

import javax.transaction.Transactional;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

@Component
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
	@Autowired
	private AuthQuery authQuery;

	@Value("${reaction.management_web_app.endpoint}")
	private String managementWebAppEndpoint;
	@Value("#{new Boolean('${reaction.mail.enabled.error_unknown}'.trim())}")
	Boolean sendMail;
	
	
	@Override
	@Transactional
	public void handleError(Event _event, Throwable t) {
		// setting the values for the mail template
        final Context context = new Context(Locale.UK);
        context.setVariable("exceptionText", t.getMessage());
        context.setVariable("executionFlow_name", executionFlowService.getExecutionFlow(_event.getExecutionFlow().getId()).getName());
        context.setVariable("event_identifier", _event.getIdentifier());
        context.setVariable("event_id", _event.getId());
        context.setVariable("web_gui_url", managementWebAppEndpoint);
        // sending the mail
        if (sendMail) {
	        List<String> recipients = null;
	        if (_event.getExecutionFlow().getErrorMailSendingRecipients() != null && _event.getExecutionFlow().getErrorMailSendingRecipients().size() > 0) {
	        	// if the error mail sending is checked in the get recipients from there
	        	recipients = _event.getExecutionFlow().getErrorMailSendingRecipients();
	        } else {
	        	// otherwise the recipients are the members of the access groups assigned to the flow
	        	recipients = authQuery.getEmailsByAccesGroups(_event.getExecutionFlow().getAccessGroups());
	        }
			mailSender.sendMail(recipients, "Reaction Engine - Unknown error occured when running the execution flow!", _event, context, "unknownErrorMailTemplate");
        }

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
//		StringWriter sw = new StringWriter();
//		t.printStackTrace(new PrintWriter(sw));
		EventLife eventLife = EventLife.builder()
									   .eventDate(now)
									   .event(savedEvent)
									   .errorMessage(t.getLocalizedMessage())
									   .order(9999)
									   .eventStatus(EventStatusEnum.INTERNAL_ERROR).build();
		eventLife.addToHistory();
		EventLife savedEventLife = eventLifeService.save( eventLife );
		LOGGER.debug("The following EvenLife is saved: \n{}", savedEventLife);
	}


}
