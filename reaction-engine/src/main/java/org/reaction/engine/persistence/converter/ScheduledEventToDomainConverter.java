package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.ScheduledEvent;
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledEventEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.springframework.beans.factory.annotation.Autowired;

public class ScheduledEventToDomainConverter<A, B> implements SuperConverter<ScheduledEventEntity, ScheduledEvent> {

	
	@Autowired
	private WorkflowToDomainConverter<WorkflowEntity, Workflow> workflowToDomainConverter;


	@Override
	public ScheduledEvent apply(ScheduledEventEntity e) {
		if (e == null) {
			return null;
		}
		ScheduledEvent d = ScheduledEvent.builder()
				 	   					 .id(e.getId())
				 	   					 .cronExpression(e.getCronExpression())
				 	   					 .reason(e.getReason())
				 	   					 .workflow(workflowToDomainConverter.convert(e.getWorkflowEntity())).build();
		return d;
	}


}
