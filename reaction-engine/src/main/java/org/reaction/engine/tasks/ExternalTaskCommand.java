package org.reaction.engine.tasks;

import org.reaction.common.domain.Command;
import org.reaction.common.domain.ExternalTask;
//import org.reaction.engine.communication.CallExecutorAgent;


public class ExternalTaskCommand implements Command {

	
	private ExternalTask externalTask;
//	private CallExecutorAgent callExecutorAgent;
	
	public ExternalTaskCommand(ExternalTask externalTask) {
		this.externalTask = externalTask;
	}
	
	@Override
	public String execute(String value) {
		
//		return callExecutorAgent.call(externalTask.getHost(), externalTask.getCommand());
	}
	
}