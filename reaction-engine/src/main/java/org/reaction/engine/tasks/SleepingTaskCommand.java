package org.reaction.engine.tasks;

import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.InternalSleepingTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionRuntimeException;


public class SleepingTaskCommand extends SuperNextCommand {

	
	private InternalSleepingTask internalSleepingTask;
	
	
	public SleepingTaskCommand(InternalSleepingTask internalSleepingTask) {
		this.internalSleepingTask = internalSleepingTask;
	}
	

	@Override
	protected void _execute(EventLife eventLife) {
		// sleeping
		try {
			Thread.sleep(internalSleepingTask.getMs());
		} catch (InterruptedException e) {
			throw new ReactionRuntimeException("Exception during the sleeping task!", e);
		}
		// calling the next task
		next(null);
	}


	@Override
	public SuperTask getSuperTask() {
		return internalSleepingTask;
	}
	 
}