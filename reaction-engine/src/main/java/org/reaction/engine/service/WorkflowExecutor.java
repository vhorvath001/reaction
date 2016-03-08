package org.reaction.engine.service;

import java.util.List;

import org.reaction.common.domain.Command;
import org.reaction.common.domain.Workflow;
import org.springframework.stereotype.Service;

@Service
public class WorkflowExecutor {

	
	public void execute(Workflow workflow) {
		// using a loop to execute the commands but at if-else a recursive call is required (as other tasks can be in the main flow (on the same level) after the if-else)
		process(workflow.getTasks());
	}

	
	private void process(List<Command> tasks) {
		String returnedValue = null;
		for(Command task : tasks){
			// execute the task
			returnedValue = task.execute(returnedValue);
		}
	}
	
}
