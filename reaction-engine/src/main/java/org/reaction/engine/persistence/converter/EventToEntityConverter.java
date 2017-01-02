package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.Event;
import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ScheduledEventEntity;
import org.reaction.engine.persistence.model.WorkflowEntity;
import org.reaction.engine.persistence.service.SystmService;
import org.springframework.beans.factory.annotation.Autowired;

public class EventToEntityConverter<A, B> implements SuperConverter<Event, EventEntity> {

	
	@Autowired
	private SystmService systmService;
	
	
	@Override
	public EventEntity apply(Event d) {
		if (d == null) {
			return null;
		}
		ErrorSourceEntity errorSourceEntity = ErrorSourceEntity.builder()
															   .id(d.getErrorSource().getId()).build();
		WorkflowEntity workflowEntity = WorkflowEntity.builder()
													  .id(d.getWorkflow().getId()).build();
		ScheduledEventEntity scheduledEventEntity = ScheduledEventEntity.builder()
																		.id(d.getScheduledEvent().getId()).build();
		
		EventEntity e = EventEntity.builder()
								   .errorSourceEntity(errorSourceEntity)
								   .systmEntity( systmService.getSystmEntity(d.getSystmId()) )
								   .id(d.getId())
								   .identifier(d.getIdentifier())
								   .logLevel(d.getLogLevel())
								   .eventType(d.getEventType())
							 	   .startDate(d.getStartDate())
							 	   .endDate(d.getEndDate())
							 	   .firstEventArrived(d.getFirstEventArrived())
							 	   .successful(d.getSuccessful())
							 	   .reason(d.getReason())
							 	   .workflowEntity(workflowEntity)
							 	   .scheduledEventEntity(scheduledEventEntity)
								   .message(d.getMessage()).build();
		return e;
	}


}
