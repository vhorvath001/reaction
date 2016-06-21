package org.reaction.engine.scheduling.utils;

import java.util.List;

import org.reaction.common.domain.ScheduledTask;
import org.reaction.engine.persistence.service.ScheduledTaskService;
import org.reaction.engine.scheduling.Scheduler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.ContextStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ReschedulerAtStartupListener {
	
	
	@Autowired
	private Scheduler scheduler;
	@Autowired
	private ScheduledTaskService scheduledTaskService;
	
	
    @EventListener({ContextStartedEvent.class})
    void contextRefreshedEvent() {
        // rescheduling all the scheduled tasks that haven't started yet
    	// TODO in cluster environment the tasks will be scheduled on all the nodes BUT likely it is not a big problem as the SELECT .. FOR UPDATE query will filter them in ScheduledRunnable
    	List<ScheduledTask> scheduledTasks = scheduledTaskService.getTasksNotBeingExecuted();
    	scheduledTasks.stream().forEach(s -> scheduler.schedule(s));
    }
    
}
