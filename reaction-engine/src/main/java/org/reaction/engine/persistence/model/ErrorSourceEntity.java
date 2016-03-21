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

import lombok.Builder;

@Entity
@Table(name = "ERROR_SOURCE")
@Builder
public class ErrorSourceEntity {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private long id;
	
	@Column(name = "ERROR_NAME")
	private String errorName;
	
	@Column(name = "SYSTEM")
	private String system;
	
	@Column(name = "HOST")
	private String host;
	
	@Column(name = "MESSAGE")
	private String message;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "WORKFLOW_ID")
	private WorkflowEntity workflowEntity;

	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getErrorName() {
		return errorName;
	}

	public void setErrorName(String errorName) {
		this.errorName = errorName;
	}

	public String getSystem() {
		return system;
	}

	public void setSystem(String system) {
		this.system = system;
	}

	public String getHost() {
		return host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public WorkflowEntity getWorkflowEntity() {
		return workflowEntity;
	}

	public void setWorkflowEntity(WorkflowEntity workflowEntity) {
		this.workflowEntity = workflowEntity;
	}
	
	
	
}
