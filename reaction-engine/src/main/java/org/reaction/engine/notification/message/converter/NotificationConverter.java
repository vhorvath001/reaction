package org.reaction.engine.notification.message.converter;

import org.reaction.common.domain.Event;
import org.reaction.engine.notification.message.NotificationMessage;

public interface NotificationConverter <T extends NotificationMessage> {

	Event convert(T message, Long systmId);

}
