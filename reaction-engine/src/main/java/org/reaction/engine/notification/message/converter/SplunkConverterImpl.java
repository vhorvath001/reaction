package org.reaction.engine.notification.message.converter;

import java.util.UUID;

import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.notification.message.SplunkMessage;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class SplunkConverterImpl implements NotificationConverter <SplunkMessage> {

    @Override
    public Event convert(SplunkMessage message, Long systmId) {
        String messageText = message.getMessage();
        if (StringUtils.isEmpty(messageText)) {
            throw new ReactionRuntimeException("The Splunk message doesn't contain a text message!");
        }

        Event event = Event.builder().startDate(message.getDate())
                                     .identifier(UUID.randomUUID().toString())
                                     .initiatedBy(EventInitiatorEnum.BY_SPLUNK)
                                     .message(messageText)
                                     .systmId(systmId).build();
        
        return event;
    }
	
}