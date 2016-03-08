package org.reaction.engine.tasks;

import org.reaction.common.domain.Command;
import org.reaction.common.exception.ReactionRuntimeException;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SleepingTaskCommand implements Command {

	 private long ms;

	@Override
	public String execute(String value) {
		try {
			Thread.sleep(ms);
			return null;
		} catch (InterruptedException e) {
			throw new ReactionRuntimeException(e);
		}
	}
	 
}
