package org.reaction.common.domain;

import org.reaction.common.domain.task.SuperTask;


public abstract class SuperCommand implements Command {

	
	protected EventLife eventLife;
	
	
	public final void execute(EventLife eventLife) {
		// storing the eventLifeId
		this.eventLife = eventLife;
		// calling the _execute
		_execute(eventLife);
	}
	
	protected abstract void _execute(EventLife eventLife);
	
	public abstract void next(final Long _taskId);
	
	public abstract SuperTask getSuperTask();
	
}
