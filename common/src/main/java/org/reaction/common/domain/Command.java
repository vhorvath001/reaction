package org.reaction.common.domain;

import org.reaction.common.exception.ReactionWorkflowException;

public interface Command {

	public void execute(EventLife eventLife) throws ReactionWorkflowException;
	
}
