package org.reaction.engine.mail;

import java.util.Arrays;

import javax.mail.internet.MimeMessage;

import org.reaction.common.contants.Constants;
import org.reaction.common.domain.Event;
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

    
	public void sendMail(String[] recipients, String subject, Event event, Context context, String emailTemplate) {
		if (recipients == null || recipients.length == 0) {
			LOGGER.warn("An email should be sent but no recipients are specified!\n\tSubject:{}\n\tEvent:{}", subject, event);
			return;
		}
		try {
	        // building the message
			ErrorMailBuilder errorMailBuilder = applicationContext.getBean("errorMailBuilder", ErrorMailBuilder.class);
			MimeMessage mimeMessage = errorMailBuilder.subject(subject)
			                                          .mimeMessage( this.emailSender.createMimeMessage() )
			                                          .from(Constants.MAIL_FROM)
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
	}

}
