package org.reaction.engine.notification;

import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.notification.message.NotificationMessage;


public interface NotificationListener <T extends NotificationMessage> {

	public void listen(T message) throws ReactionExecutionFlowException;
	
}
