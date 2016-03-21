package org.reaction.engine.tasks;

import org.reaction.common.domain.Command;
import org.reaction.common.domain.task.InternalSleepingTask;
import org.reaction.common.exception.ReactionRuntimeException;

import lombok.Builder;
import lombok.Data;


public class SleepingTaskCommand extends SuperCommand implements Command {

	
	private InternalSleepingTask task;
	
	
	public SleepingTaskCommand(InternalSleepingTask task) {
		this.task = task;
	}
	

	@Override
	public void execute() {
		// sleeping
		try {
			Thread.sleep(task.getMs());
		} catch (InterruptedException e) {
			throw new ReactionRuntimeException(e);
		}
		// calling the next task
		next(task.getId());
	}
	 
}
