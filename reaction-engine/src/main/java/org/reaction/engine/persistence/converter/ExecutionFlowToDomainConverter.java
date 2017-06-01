package org.reaction.engine.persistence.converter;


import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.reaction.common.domain.ExecutionFlow;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;


public class ExecutionFlowToDomainConverter<A, B> implements SuperConverter<ExecutionFlowEntity, ExecutionFlow> {


	@Override
	public ExecutionFlow apply(ExecutionFlowEntity e) {
		if (e == null) {
			return null;
		}
		List<String> recipients = null;
		if (e.getErrorMailSendingRecipients() != null) {
			recipients = Arrays.asList(e.getErrorMailSendingRecipients().split(",")).stream()
																					.map(r -> r.trim())
																					.collect(Collectors.toList());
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
                                    .accessGroup(e.getAccessGroup())
                                    .errorMailSendingActive(e.getErrorMailSendingActive())
                                    .errorMailSendingRecipients(recipients)
                                    .name(e.getName()).build();
		return executionFlow;
	}
	
}
