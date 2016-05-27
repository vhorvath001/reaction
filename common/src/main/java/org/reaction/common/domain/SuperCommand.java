package org.reaction.common.domain;

import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionWorkflowException;


public abstract class SuperCommand implements Command {

	
	protected EventLife eventLife;
	
	
	public final void execute(EventLife eventLife) throws ReactionWorkflowException {
		// storing the eventLifeId
		setEventLife(eventLife);
		// calling the _execute
		_execute(eventLife);
	}
	
	protected abstract void _execute(EventLife eventLife) throws ReactionWorkflowException;
	
	public abstract void next(final Long _taskId) throws ReactionWorkflowException;
	
	public abstract SuperTask getSuperTask();

	public void setEventLife(EventLife eventLife) {
		this.eventLife = eventLife;
	}
	
}
