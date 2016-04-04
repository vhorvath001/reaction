package org.reaction.engine.tasks;

public abstract class SuperCommand {

	
	public void next(Long taskId) {
		// searching for the next task to be executed
		
		// storing an EventLife record for the next task
		
		// executing the execute() method of the next task
	}
	
	
	public abstract Long getTaskId();

}
