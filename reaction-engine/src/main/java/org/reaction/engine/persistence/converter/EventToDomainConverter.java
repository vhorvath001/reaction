package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.domain.ScheduledExecutionFlow;
import org.reaction.engine.persistence.model.ErrorDetectorEntity;
import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;
import org.reaction.engine.persistence.model.ScheduledExecutionFlowEntity;
import org.springframework.beans.factory.annotation.Autowired;

public class EventToDomainConverter<A, B> implements SuperConverter<EventEntity, Event> {

	
	@Autowired
	private ErrorDetectorToDomainConverter<ErrorDetectorEntity, ErrorDetector> errorDetectorToDomainConverter;
	@Autowired
	private ExecutionFlowToDomainConverter<ExecutionFlowEntity, ExecutionFlow> executionFlowToDomainConverter;
	@Autowired
	private ScheduledExecutionFlowToDomainConverter<ScheduledExecutionFlowEntity, ScheduledExecutionFlow> scheduledExecutionFlowToDomainConverter;


	@Override
	public Event apply(EventEntity e) {
		if (e == null) {
			return null;
		}
		Event d = Event.builder()
				 	   .errorDetector( errorDetectorToDomainConverter.convert(e.getErrorDetectorEntity()) )
				 	   .systmId(
				 			  e.getSystmEntity() == null ? null : e.getSystmEntity().getId()
				 		)
				 	   .id(e.getId())
				 	   .identifier(e.getIdentifier())
				 	   .logLevel(e.getLogLevel())
				 	   .initiatedBy(e.getInitiatedBy())
				 	   .status(e.getStatus())
				 	   .startDate(e.getStartDate())
				 	   .endDate(e.getEndDate())
				 	   .firstEventArrived(e.getFirstEventArrived())
				 	   .multipleEventsCounter(e.getMultipleEventsCounter())
				 	   .successful(e.getSuccessful())
				 	   .started(e.getStarted())
				 	   .reason(e.getReason())
				 	   .executionFlow(executionFlowToDomainConverter.convert(e.getExecutionFlowEntity()))
				 	   .scheduledExecutionFlow(scheduledExecutionFlowToDomainConverter.convert(e.getScheduledExecutionFlowEntity()))
				 	   .message(e.getMessage()).build();
		return d;
	}


}
