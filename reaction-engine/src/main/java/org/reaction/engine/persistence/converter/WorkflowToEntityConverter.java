package org.reaction.engine.persistence.converter;


import org.reaction.common.domain.Workflow;
import org.reaction.engine.persistence.model.WorkflowEntity;


public class WorkflowToEntityConverter<A, B> implements SuperConverter<Workflow, WorkflowEntity> {


	@Override
	public WorkflowEntity apply(Workflow d) {
		if (d == null) {
			return null;
		}
		// setting the basic properties
		WorkflowEntity Workflowentity = WorkflowEntity.builder()
                                                      .id(d.getId())
                                                      .multipleEventsCnt(d.getMultipleEventsCnt())
                                                      .multipleEventsTimeframe(d.getMultipleEventsTimeframe())
                                                      .timeBetweenExecutions(d.getTimeBetweenExecutions())
                                                      .name(d.getName()).build();
		return Workflowentity;
	}
	
}
