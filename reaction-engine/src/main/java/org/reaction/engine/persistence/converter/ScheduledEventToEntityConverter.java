package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledEventEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;

public class ScheduledEventToEntityConverter<A, B> implements SuperConverter<ScheduledEvent, ScheduledEventEntity> {

	
	@Override
	public ScheduledEventEntity apply(ScheduledEvent d) {
		if (d == null) {
			return null;
		}
		WorkflowEntity workflowEntity = WorkflowEntity.builder()
													  .id(d.getWorkflow().getId()).build();
		
		ScheduledEventEntity e = ScheduledEventEntity.builder()
								   					 .id(d.getId())
								   					 .cronExpression(d.getCronExpression())
								   					 .reason(d.getReason())
								   					 .workflowEntity(workflowEntity).build();
		return e;
	}


}
