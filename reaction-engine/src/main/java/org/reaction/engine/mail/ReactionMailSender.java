package org.reaction.engine.mail;

import java.util.Arrays;

import javax.mail.internet.MimeMessage;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.engine.persistence.service.ErrorDetectorService;
import org.reaction.engine.persistence.service.ExecutionFlowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.context.Context;


public class ReactionMailSender {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReactionMailSender.class);
	
	@Autowired
	private ApplicationContext applicationContext;
    @Autowired
    public JavaMailSender emailSender;
    @Autowired
    private ExecutionFlowService executionFlowService;
    @Autowired
    private ErrorDetectorService errorDetectorService;

    
	public void sendMail(String[] recipients, String subject, Event event, Context context, String emailTemplate) {
		// if sending mail at error is set then send the mail
		ExecutionFlow executionFlow = event.getErrorDetector() != null ? errorDetectorService.getErrorDetectorById(event.getErrorDetector().getId()).getExecutionFlow() : event.getExecutionFlow();
LOGGER.trace("executionFlow:{}",executionFlow);
LOGGER.trace("executionFlowService:{}",executionFlowService);
LOGGER.trace("event:{}",event);
		executionFlow = executionFlowService.getExecutionFlow(executionFlow.getId());
		if (executionFlow.getErrorMailSendingActive()) {
			if (executionFlow.getErrorMailSendingRecipients() != null && executionFlow.getErrorMailSendingRecipients().size() > 0) {
				String from = "Reaction-admin@NOREPLY";
				try {
			        // building the message
					ErrorMailBuilder errorMailBuilder = applicationContext.getBean("errorMailBuilder", ErrorMailBuilder.class);
					MimeMessage mimeMessage = errorMailBuilder.subject(subject)
					                                          .mimeMessage( this.emailSender.createMimeMessage() )
					                                          .from(from)
					                                          .context(context)
					                                          .emailTemplate(emailTemplate)
					                                          .to(recipients).build();
					// send it
			        this.emailSender.send(mimeMessage);
			        LOGGER.debug("Email sent to {}", Arrays.toString(recipients));
				} catch(Exception e) {
					LOGGER.error("While sending the following mail an exception occurred!\n\tSubject:{}\n\tTo:{}\n\tEvent:{}", subject, recipients, event);
					LOGGER.error("",e);
				}
			} else {
				LOGGER.warn("An email should be sent in case of error but no recipients are specified for the execution flow '{}'", executionFlow.getName());
			}
		} else {
			LOGGER.debug("The ErrorMailSendingActive is false so no mail will be sent.");
		}
	}

}
