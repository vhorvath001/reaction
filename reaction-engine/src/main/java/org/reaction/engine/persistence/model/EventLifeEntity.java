package org.reaction.engine.persistence.model;

import java.util.Calendar;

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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.reaction.common.contants.EventStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "EVENT_LIFE")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class EventLifeEntity {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long id;
	
	@Column(name = "DATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Calendar date;
	
	@Column(name = "ORDR")
	private Integer order;
	
	// it is the response of the external task
	@Column(name = "RESULT")
	private String result;
	
	@Column(name = "EXT_COMMAND_SUCCESSFUL")
	private Boolean extCommandSuccesful;

	@Column(name = "STATUS")
	@Enumerated(EnumType.STRING)
	private EventStatusEnum eventStatus;
	
	@Column(name = "HISTORY")
	private String history;
	
	@Column(name = "ERROR_MESSAGE")
	private String errorMessage;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EVENT_ID")
	private EventEntity eventEntity;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "TASK_ID")
	private TaskEntity taskEntity;

	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Calendar getDate() {
		return date;
	}

	public void setDate(Calendar date) {
		this.date = date;
	}

	public Integer getOrder() {
		return order;
	}

	public void setOrder(Integer order) {
		this.order = order;
	}

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public EventStatusEnum getEventStatus() {
		return eventStatus;
	}

	public void setEventStatus(EventStatusEnum eventStatus) {
		this.eventStatus = eventStatus;
	}

	public EventEntity getEventEntity() {
		return eventEntity;
	}

	public void setEventEntity(EventEntity eventEntity) {
		this.eventEntity = eventEntity;
	}

	public TaskEntity getTaskEntity() {
		return taskEntity;
	}

	public void setTaskEntity(TaskEntity taskEntity) {
		this.taskEntity = taskEntity;
	}

	public Boolean getExtCommandSuccesful() {
		return extCommandSuccesful;
	}

	public void setExtCommandSuccesful(Boolean extCommandSuccesful) {
		this.extCommandSuccesful = extCommandSuccesful;
	}

	public String getHistory() {
		return history;
	}

	public void setHistory(String history) {
		this.history = history;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}


}