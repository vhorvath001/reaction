package org.reaction.common.domain;

public interface Command {

	public void execute(Long eventLifeId);
	
}
