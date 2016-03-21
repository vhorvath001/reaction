package org.reaction.common.domain.task;

import java.util.List;

import org.reaction.common.contants.OperationEnum;
import org.reaction.common.domain.Command;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InternalIfElseTask extends SuperTask {

	private OperationEnum ifOperation;
	private String ifValue;
	private List<Command> ifBranchCommands;
	private List<Command> elseBranchCommands;

}
