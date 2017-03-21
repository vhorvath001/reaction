package org.reaction.engine.scheduling.utils;

import java.util.List;
import java.util.stream.Collectors;

import org.reaction.common.domain.ScheduledEvent;
import org.reaction.engine.persistence.service.ScheduledEventService;
import org.reaction.engine.scheduling.Scheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ReschedulerAtStartupListener {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ReschedulerAtStartupListener.class);
	
	
	@Autowired
	private Scheduler scheduler;
	@Autowired
	private ScheduledEventService scheduledEventService;
	
	
    @EventListener({ContextRefreshedEvent.class})
    void contextRefreshedEvent() {
        // rescheduling all the scheduled tasks that haven't started yet
    	// TODO in cluster environment the tasks will be scheduled on all the nodes BUT likely it is not a big problem as the SELECT .. FOR UPDATE query will filter them in ScheduledRunnable
    	List<ScheduledEvent> scheduledEvents = scheduledEventService.getTasksNotBeingExecuted();
		LOGGER.info("The following event will be rescheduled:\n{}", scheduledEvents.stream().map(ScheduledEvent::toString).collect(Collectors.joining("\n")));
    	
    	scheduledEvents.stream().forEach(s -> scheduler.schedule(s));
    }
    
}
