package org.reaction.common.domain;

import java.util.List;

import org.reaction.common.contants.ExecutionFlowStatusEnum;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExecutionFlow {

	
	private Long id;
	private String name;
	private Integer timeBetweenExecutions;
	private Integer multipleEventsCnt;
	private Integer multipleEventsTimeframe;
	private Boolean confirmationNeeded;
	private Integer executionTime;
	private ExecutionFlowStatusEnum status;
	private List<String> accessGroups;
	private Boolean errorMailSendingActive;
	private List<String> errorMailSendingRecipients;
	private Boolean startMailSendingActive;
	private List<String> startMailSendingRecipients;
	
	
}