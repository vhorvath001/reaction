package org.reaction.engine.notification;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.queue.LimitedSet;
import org.reaction.engine.notification.message.NotificationMessage;
import org.reaction.engine.notification.message.converter.NotificationConverter;
import org.reaction.engine.persistence.service.ErrorDetectorService;
import org.reaction.engine.persistence.service.EventService;
import org.reaction.engine.service.EventMachineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class AbstractNotificationListener <T extends NotificationMessage> implements NotificationListener<T> {

	
    private static final Logger LOGGER = LoggerFactory.getLogger(AbstractNotificationListener.class);
    
    
	@Autowired
	private NotificationConverter<T> notificationConverter;
	@Autowired
	private EventMachineService eventMachineService;
    @Autowired
    private ErrorDetectorService errorDetectorService;
    @Autowired
    private EventService eventService;

    // max 1000 identifiers can be in the cache
    public Queue<String> identifierCache = new ConcurrentLinkedQueue<String>(new LimitedSet<String>(1000));
    
	
	protected void execute(T message, Long systmId) throws ReactionExecutionFlowException {
        // check if the event was submitted already (sometimes the same event came here twice... not sure why but with this it can be ruled out)
        if (isInCache(message.getUuid())) {
            return;
        }

        Event event = notificationConverter.convert(message, systmId);
        LOGGER.debug("I built the following Event: \n{}", event);
        
        ErrorDetector errorDetector = errorDetectorService.search(event, systmId);
        // process the event -> start a executionFlow (if error detector was found) or ignore the event
        if (errorDetector != null) {
            LOGGER.debug("I have found the following ErrorDetector for the event: \n{}", errorDetector);
            
            event.setErrorDetector(errorDetector);
            event.setExecutionFlow(errorDetector.getExecutionFlow());
            eventMachineService.processEvent(event);
        } else {
            LOGGER.warn("No ErrorDetector record belongs to arrived event => it cannot be processed, it is ignored.");
        }
	}
	
	
    // check if the event was already sent in by the worker (ie. there was a timeout exception while the worker sent in an event to be reported 
    //     -> due to the exception the client will send the event again but the engine already started to process it => 2 events in the engine instead of one!!)
    //      added an index to the identifier column of the EVENT table  
    private boolean isInCache(String uuid) {
        synchronized (identifierCache) {
            boolean in = false;
            if (identifierCache.contains(uuid)) {
                LOGGER.warn("An event with the same identifier {} was already arrived to the controller! This one is ignored.", uuid);
                in = true;
            } else {
                // TODO investigate: perhaps I don't need the eventService.getEventByIdentifier(...) call as checking the identifierCache is enough
                Event existingEvent = eventService.getEventByIdentifier(uuid);
                if (existingEvent != null) {
                    LOGGER.warn("An event with the same identifier {} was already processed! This one is ignored. The event to be found is {}", uuid, existingEvent);
                    in = true;
                }
            }
            // adding to the cache
            identifierCache.add(uuid);
            return in;
        }
    }
	
}
