package org.reaction.engine.scheduling.utils;

import javax.transaction.Transactional;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledTask;
import org.reaction.common.exception.ReactionWorkflowException;
import org.reaction.engine.persistence.service.ScheduledTaskService;
import org.reaction.engine.service.WorkflowMachineService;
import org.reaction.engine.utils.ErrorHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

public class ScheduledRunnable implements Runnable {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(ScheduledRunnable.class);

	private ScheduledTask scheduledTask = null;
	@Autowired
	private WorkflowMachineService workflowMachineService;
	@Autowired
	private ScheduledTaskService scheduledTaskService;
	@Autowired
	private ErrorHandler errorHandler;
	
	
	public ScheduledRunnable(ScheduledTask scheduledTask) {
		this.scheduledTask = scheduledTask;
	}
	
	
	@Transactional
	@Override
	public void run() {
		LOGGER.info("Starting the scheduled task! {}", scheduledTask);
		try {
			// using SELECT .. FOR UPDATE to check if this task hasn't been executed yet (important in clustered environment)
			if (scheduledTaskService.isTaskExecuted(scheduledTask)) {
				LOGGER.warn("The ScheduledTask (id={} has been already executed (likely by another node in the cluster)!", scheduledTask.getId());
				return;
			}
			
			// updating the isStarted of ScheduledTask to true
			scheduledTask.setIsStarted(true);
			scheduledTaskService.save(scheduledTask);
			
			// start the workflow
			workflowMachineService.startIt(scheduledTask.getEvent());
		} catch (Throwable t) {
			LOGGER.error("Error happened when processing the event!", t);
			errorHandler.handleError(scheduledTask.getEvent(), t);
		}
	}

}