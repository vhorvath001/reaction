package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledExecutionFlow;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.engine.persistence.model.ErrorDetectorEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledExecutionFlowEntity;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;

public class ScheduledExecutionFlowToEntityConverter<A, B> implements SuperConverter<ScheduledExecutionFlow, ScheduledExecutionFlowEntity> {

	
	@Override
	public ScheduledExecutionFlowEntity apply(ScheduledExecutionFlow d) {
		if (d == null) {
			return null;
		}
		ExecutionFlowEntity executionFlowEntity = ExecutionFlowEntity.builder()
													  .id(d.getExecutionFlow().getId()).build();
		
		ScheduledExecutionFlowEntity e = ScheduledExecutionFlowEntity.builder()
								   					 .id(d.getId())
								   					 .cronExpression(d.getCronExpression())
								   					 .reason(d.getReason())
								   					 .executionFlowEntity(executionFlowEntity).build();
		return e;
	}


}
