package org.reaction.common.domain;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
public class CommandsToBeExecuted {

	
	private Long id;
	private Boolean executed;
	private EventLife eventLife;

}
