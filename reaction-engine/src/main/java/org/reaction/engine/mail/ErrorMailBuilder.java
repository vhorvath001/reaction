package org.reaction.engine.mail;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class ErrorMailBuilder {

	private String subject;
	private MimeMessage mimeMessage;
	private String[] to;
	private String from;
	private String emailTemplate;
	private Context context;

	@Autowired
	private TemplateEngine templateEngine;
	
	
	private ErrorMailBuilder() {
	}
	
	
    public MimeMessage build() throws MessagingException {
        final MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, false, "UTF-8");
        messageHelper.setSubject(subject);
        messageHelper.setTo(to);
        messageHelper.setFrom(from);

        final String htmlContent = this.templateEngine.process(emailTemplate, context);
        messageHelper.setText(htmlContent, true);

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