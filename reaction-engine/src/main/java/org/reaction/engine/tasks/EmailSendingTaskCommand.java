package org.reaction.engine.tasks;

import java.util.Calendar;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.EmailSendingTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import lombok.ToString;

@ToString(exclude = {"emailSender"})
public class EmailSendingTaskCommand extends SuperNextCommand {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(EmailSendingTaskCommand.class);

	private EmailSendingTask emailSendingTask;
    @Autowired
    public JavaMailSender emailSender;	
	
	public EmailSendingTaskCommand(EmailSendingTask emailSendingTask) {
		this.emailSendingTask = emailSendingTask;
	}

	
	@Override
	protected void _execute(EventLife eventLife) throws ReactionExecutionFlowException {
		LOGGER.debug("Executing an email sending command. eventLife: {}", eventLife);

		SimpleMailMessage message = new SimpleMailMessage(); 
        message.setTo( emailSendingTask.getRecipients().toArray(new String[0]) ); 
        message.setSubject(emailSendingTask.getSubject()); 
        message.setText(emailSendingTask.getContent());
        
        emailSender.send(message);
        
		next(null);
	}

	
	@Override
	public SuperTask getSuperTask() {
		return emailSendingTask;
	}

}
