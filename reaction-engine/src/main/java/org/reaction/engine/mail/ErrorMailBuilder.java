package org.reaction.engine.mail;

import java.util.Locale;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.ExecutionFlow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring4.SpringTemplateEngine;

@Service
public class ErrorMailBuilder {

	public static ErrorMailBuilder INSTANCE = new ErrorMailBuilder();
	
	private String subject;
	private MimeMessage mimeMessage;
	private String[] to;
	private String from;
	private String emailTemplate;
	private Context context;

	@Autowired
	private SpringTemplateEngine templateEngine;


	
	
	private ErrorMailBuilder() {
	}
	
	
    public MimeMessage build() throws MessagingException {

        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage,true, "UTF-8");
        message.setSubject(subject);
        message.setTo(to);
        message.setFrom(from);

        final String htmlContent = this.templateEngine.process(emailTemplate, context);
        message.setText(htmlContent, true);

        return mimeMessage;
    }
    
    public ErrorMailBuilder subject(String subject) {
    	this.subject = subject;
    	return this;
    }

    public ErrorMailBuilder mimeMessage(MimeMessage mimeMessage) {
    	this.mimeMessage = mimeMessage;
    	return this;
    }

    public ErrorMailBuilder to(String[] to) {
    	this.to = to;
    	return this;
    }

    public ErrorMailBuilder from(String from) {
    	this.from = from;
    	return this;
    }
    
    public ErrorMailBuilder context(Context context) {
    	this.context = context;
    	return this;
    }
    
    public ErrorMailBuilder emailTemplate(String emailTemplate) {
    	this.emailTemplate = emailTemplate;
    	return this;
    }

}