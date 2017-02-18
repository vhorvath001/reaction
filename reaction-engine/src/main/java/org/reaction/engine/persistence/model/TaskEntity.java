package org.reaction.engine.persistence.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.reaction.common.contants.InternalTaskEnum;
import org.reaction.common.contants.OperationEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.ToString;


@Entity
@Table(name = "TASK")
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TaskEntity {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long id;

	@Column(name = "NAME")
	private String name;

	@Column(name = "ORDR")
	private Integer order;
	
	@Column(name = "COMMAND")
	private String command;
	
	@Column(name = "HOST")
	private String host;
	
	@Column(name = "INTERNAL_TASK")
	@Enumerated(EnumType.STRING)
	private InternalTaskEnum internalTask;
	
	@Column(name = "SLEEPING_TIME")
	private Long sleepingTime;
	
	@Column(name = "IF_OPERATION")
	@Enumerated(EnumType.STRING)
	private OperationEnum ifOperation;

	@Column(name = "IF_VALUE")
	private String ifValue;

	@Column(name = "OUTPUT_PATTERN")
	private String outputPattern;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EXECUTION_FLOW_ID")
	private ExecutionFlowEntity executionFlowEntity;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PRIMARY_TASK_ID")
	// it is for the commands if the 'if' condition is true; or for the commands in a 'loop' task
	private TaskEntity primaryTaskEntity;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SECONDARY_TASK_ID")
	// it is for the commands if the 'if' condition is false; it doesn't make sense for 'loop'
	private TaskEntity secondaryTaskEntity;

	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getOrder() {
		return order;
	}

	public void setOrder(Integer order) {
		this.order = order;
	}

	public String getCommand() {
		return command;
	}

	public void setCommand(String command) {
		this.command = command;
	}

	public String getHost() {
		return host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public InternalTaskEnum getInternalTask() {
		return internalTask;
	}

	public void setInternalTask(InternalTaskEnum internalTask) {
		this.internalTask = internalTask;
	}

	public Long getSleepingTime() {
		return sleepingTime;
	}

	public void setSleepingTime(Long sleepingTime) {
		this.sleepingTime = sleepingTime;
	}

	public OperationEnum getIfOperation() {
		return ifOperation;
	}

	public void setIfOperation(OperationEnum ifOperation) {
		this.ifOperation = ifOperation;
	}

	public String getIfValue() {
		return ifValue;
	}

	public void setIfValue(String ifValue) {
		this.ifValue = ifValue;
	}

	public TaskEntity getPrimaryTaskEntity() {
		return primaryTaskEntity;
	}

	public void setPrimaryTaskEntity(TaskEntity primaryTaskEntity) {
		this.primaryTaskEntity = primaryTaskEntity;
	}

	public TaskEntity getSecondaryTaskEntity() {
		return secondaryTaskEntity;
	}

	public void setSecondaryTaskEntity(TaskEntity secondaryTaskEntity) {
		this.secondaryTaskEntity = secondaryTaskEntity;
	}

	public String getOutputPattern() {
		return outputPattern;
	}

	public void setOutputPattern(String outputPattern) {
		this.outputPattern = outputPattern;
	}

	public ExecutionFlowEntity getExecutionFlowEntity() {
		return executionFlowEntity;
	}

	public void setExecutionFlowEntity(ExecutionFlowEntity executionFlowEntity) {
		this.executionFlowEntity = executionFlowEntity;
	}


}
