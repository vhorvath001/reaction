package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.engine.persistence.model.ErrorDetectorEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledEventEntity;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;
import org.springframework.beans.factory.annotation.Autowired;

public class ScheduledEventToDomainConverter<A, B> implements SuperConverter<ScheduledEventEntity, ScheduledEvent> {

	
	@Autowired
	private ExecutionFlowToDomainConverter<ExecutionFlowEntity, ExecutionFlow> executionFlowToDomainConverter;


	@Override
	public ScheduledEvent apply(ScheduledEventEntity e) {
		if (e == null) {
			return null;
		}
		ScheduledEvent d = ScheduledEvent.builder()
				 	   					 .id(e.getId())
				 	   					 .cronExpression(e.getCronExpression())
				 	   					 .reason(e.getReason())
				 	   					 .executionFlow(executionFlowToDomainConverter.convert(e.getExecutionFlowEntity())).build();
		return d;
	}


}
