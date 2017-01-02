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

public class EventToDomainConverter<A, B> implements SuperConverter<EventEntity, Event> {

	
	@Autowired
	private ErrorSourceToDomainConverter<ErrorSourceEntity, ErrorSource> errorSourceToDomainConverter;
	@Autowired
	private WorkflowToDomainConverter<WorkflowEntity, Workflow> workflowToDomainConverter;
	@Autowired
	private ScheduledEventToDomainConverter<ScheduledEventEntity, ScheduledEvent> scheduledEventToDomainConverter;


	@Override
	public Event apply(EventEntity e) {
		if (e == null) {
			return null;
		}
		Event d = Event.builder()
				 	   .errorSource( errorSourceToDomainConverter.convert(e.getErrorSourceEntity()) )
				 	   .systmId(e.getSystmEntity().getId())
				 	   .id(e.getId())
				 	   .identifier(e.getIdentifier())
				 	   .logLevel(e.getLogLevel())
				 	   .eventType(e.getEventType())
				 	   .startDate(e.getStartDate())
				 	   .endDate(e.getEndDate())
				 	   .firstEventArrived(e.getFirstEventArrived())
				 	   .successful(e.getSuccessful())
				 	   .reason(e.getReason())
				 	   .workflow(workflowToDomainConverter.convert(e.getWorkflowEntity()))
				 	   .scheduledEvent(scheduledEventToDomainConverter.convert(e.getScheduledEventEntity()))
				 	   .message(e.getMessage()).build();
		return d;
	}


}
