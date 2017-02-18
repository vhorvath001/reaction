package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.engine.persistence.model.ErrorDetectorEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledEventEntity;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;

public class ScheduledEventToEntityConverter<A, B> implements SuperConverter<ScheduledEvent, ScheduledEventEntity> {

	
	@Override
	public ScheduledEventEntity apply(ScheduledEvent d) {
		if (d == null) {
			return null;
		}
		ExecutionFlowEntity executionFlowEntity = ExecutionFlowEntity.builder()
													  .id(d.getExecutionFlow().getId()).build();
		
		ScheduledEventEntity e = ScheduledEventEntity.builder()
								   					 .id(d.getId())
								   					 .cronExpression(d.getCronExpression())
								   					 .reason(d.getReason())
								   					 .executionFlowEntity(executionFlowEntity).build();
		return e;
	}


}
