package org.reaction.engine.persistence.converter;


import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.model.WorkflowEntity;


public class WorkflowToDomainConverter<A, B> implements SuperConverter<WorkflowEntity, Workflow> {


	@Override
	public Workflow apply(WorkflowEntity e) {
		if (e == null) {
			return null;
		}
		// setting the basic properties
		Workflow workflow = Workflow.builder()
                                    .id(e.getId())
                                    .multipleEventsCnt(e.getMultipleEventsCnt())
                                    .multipleEventsTimeframe(e.getMultipleEventsTimeframe())
                                    .timeBetweenExecutions(e.getTimeBetweenExecutions())
                                    .name(e.getName()).build();
		return workflow;
	}
	
}
