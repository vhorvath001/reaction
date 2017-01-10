package org.reaction.engine.persistence.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "ERROR_SOURCE")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ErrorSourceEntity {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long id;
	
	@Column(name = "ERROR_NAME")
	private String errorName;
	
	@Column(name = "MESSAGE_PATTERN")
	private String messagePattern;
	
	@Column(name = "ACTIVATED")
	private boolean activated;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "WORKFLOW_ID")
	private WorkflowEntity workflowEntity;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SYSTM_ID")
	private SystmEntity systmEntity;

	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getErrorName() {
		return errorName;
	}

	public void setErrorName(String errorName) {
		this.errorName = errorName;
	}

	public WorkflowEntity getWorkflowEntity() {
		return workflowEntity;
	}

	public void setWorkflowEntity(WorkflowEntity workflowEntity) {
		this.workflowEntity = workflowEntity;
	}

	public SystmEntity getSystmEntity() {
		return systmEntity;
	}

	public void setSystmEntity(SystmEntity systmEntity) {
		this.systmEntity = systmEntity;
	}

	public String getMessagePattern() {
		return messagePattern;
	}

	public void setMessagePattern(String messagePattern) {
		this.messagePattern = messagePattern;
	}

	public boolean isActivated() {
		return activated;
	}

	public void setActivated(boolean activated) {
		this.activated = activated;
	}
	
	
	
}
