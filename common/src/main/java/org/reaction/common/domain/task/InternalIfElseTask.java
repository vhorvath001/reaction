package org.reaction.common.domain.task;

import org.reaction.common.contants.OperationEnum;
import org.reaction.common.domain.SuperCommand;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Builder
@EqualsAndHashCode(callSuper=true)
public class InternalIfElseTask extends SuperTask {

	private OperationEnum ifOperation;
	private String ifValue;
	private SuperCommand firstCommandInIf;
	private SuperCommand firstCommandInElse;

}
