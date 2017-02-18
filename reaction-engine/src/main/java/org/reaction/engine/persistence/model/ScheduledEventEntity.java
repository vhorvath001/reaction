package org.reaction.engine.persistence.model;

import java.util.Calendar;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.reaction.common.contants.EventTypeEnum;
import org.reaction.common.contants.LogLevelEnum;
import org.reaction.engine.persistence.model.EventEntity.EventEntityBuilder;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "SCHEDULED_EVENT")
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledEventEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	// set a reason why the executionFlow is scheduled
	// no meaning for INITIATED_BY_LOG events
	@Column(name = "REASON")
	private String reason;
	
	@Column(name = "CRON_EXPRESSION")
	private String cronExpression;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EXECUTION_FLOW_ID")
	private ExecutionFlowEntity executionFlowEntity;

	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getCronExpression() {
		return cronExpression;
	}

	public void setCronExpression(String cronExpression) {
		this.cronExpression = cronExpression;
	}

	public ExecutionFlowEntity getExecutionFlowEntity() {
		return executionFlowEntity;
	}

	public void setExecutionFlowEntity(ExecutionFlowEntity executionFlowEntity) {
		this.executionFlowEntity = executionFlowEntity;
	}

}
