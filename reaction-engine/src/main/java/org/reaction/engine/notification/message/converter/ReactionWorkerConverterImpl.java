package org.reaction.engine.notification.message.converter;

import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.domain.Event;
import org.reaction.engine.notification.message.ReactionWorkerMessage;
import org.springframework.stereotype.Component;

@Component
public class ReactionWorkerConverterImpl implements NotificationConverter<ReactionWorkerMessage> {

	@Override
	public Event convert(ReactionWorkerMessage message, Long systmId) {
		Event event = Event.builder().logLevel(message.getLogLevel() )
		                             .systmId(systmId)
		                             .initiatedBy(EventInitiatorEnum.BY_LOG)
		                             .identifier(message.getUuid())
		                             .message(message.getMessage()).build();
		return event;
	}

}
