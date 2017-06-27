package org.reaction.common.domain.task;

import org.reaction.common.contants.OperationEnum;
import org.reaction.common.domain.SuperCommand;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@EqualsAndHashCode(callSuper=true)
@NoArgsConstructor
@AllArgsConstructor
public class InternalIfElseTask extends SuperTask {

	private OperationEnum ifOperation;
	private String ifValue;
	private Boolean ifValueNumber;
	private SuperCommand firstCommandInIf;
	private SuperCommand firstCommandInElse;

}
