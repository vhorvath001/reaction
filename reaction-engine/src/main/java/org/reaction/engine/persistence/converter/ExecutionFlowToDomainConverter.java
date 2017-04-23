package org.reaction.engine.persistence.converter;


import org.reaction.common.domain.ExecutionFlow;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;


public class ExecutionFlowToDomainConverter<A, B> implements SuperConverter<ExecutionFlowEntity, ExecutionFlow> {


	@Override
	public ExecutionFlow apply(ExecutionFlowEntity e) {
		if (e == null) {
			return null;
		}
		// setting the basic properties
		ExecutionFlow executionFlow = ExecutionFlow.builder()
                                    .id(e.getId())
                                    .multipleEventsCnt(e.getMultipleEventsCnt())
                                    .multipleEventsTimeframe(e.getMultipleEventsTimeframe())
                                    .timeBetweenExecutions(e.getTimeBetweenExecutions())
                                    .confirmationNeeded(e.getConfirmationNeeded())
                                    .executionTime(e.getExecutionTime())
                                    .status(e.getStatus())
                                    .name(e.getName()).build();
		return executionFlow;
	}
	
}
