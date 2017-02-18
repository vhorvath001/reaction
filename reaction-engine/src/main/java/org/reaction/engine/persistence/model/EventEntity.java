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

import org.reaction.common.contants.EventTypeEnum;
import org.reaction.common.contants.LogLevelEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "EVENT")
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class EventEntity {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long id;
	
	@Column(name = "IDENTIFIER")
	private String identifier;
	
	@Column(name = "LOG_LEVEL")
	@Enumerated(EnumType.STRING)
	private LogLevelEnum logLevel;
	
	@Column(name = "EVENT_TYPE")
	@Enumerated(EnumType.STRING)
	private EventTypeEnum eventType;

	@Column(name = "MESSAGE")
	private String message;
	
	@Column(name = "START_DATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Calendar startDate;

	@Column(name = "END_DATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Calendar endDate;
	
	// it makes sense only at events where more exceptions are needed to start the executionFlow (MULTIPLE... are set)
	// it contains the date of the first event arrived -> it is here only for performance reasons
	@Column(name = "FIRST_EVENT_ARRIVED")
	@Temporal(TemporalType.TIMESTAMP)
	private Calendar firstEventArrived;

	@Column(name = "SUCCESSFUL")
	private Boolean successful;
	
	// set a reason why the executionFlow is started manually
	// no meaning for INITIATED_BY_LOG events
	@Column(name = "REASON")
	private String reason;

	// it will have value only at START_MANUALLY events
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EXECUTION_FLOW_ID")
	private ExecutionFlowEntity executionFlowEntity;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ERROR_SOURCE_ID")
	private ErrorDetectorEntity errorDetectorEntity;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SYSTM_ID")
	private SystmEntity systmEntity;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SCHEDULED_EVENT_ID")
	private ScheduledEventEntity scheduledEventEntity;
	
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}

	public LogLevelEnum getLogLevel() {
		return logLevel;
	}

	public void setLogLevel(LogLevelEnum logLevel) {
		this.logLevel = logLevel;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Calendar getStartDate() {
		return startDate;
	}

	public void setStartDate(Calendar startDate) {
		this.startDate = startDate;
	}

	public Calendar getEndDate() {
		return endDate;
	}

	public void setEndDate(Calendar endDate) {
		this.endDate = endDate;
	}

	public Boolean getSuccessful() {
		return successful;
	}

	public void setSuccessful(Boolean successful) {
		this.successful = successful;
	}

	public Calendar getFirstEventArrived() {
		return firstEventArrived;
	}

	public void setFirstEventArrived(Calendar firstEventArrived) {
		this.firstEventArrived = firstEventArrived;
	}

	public EventTypeEnum getEventType() {
		return eventType;
	}

	public void setEventType(EventTypeEnum eventType) {
		this.eventType = eventType;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public ScheduledEventEntity getScheduledEventEntity() {
		return scheduledEventEntity;
	}

	public void setScheduledEventEntity(ScheduledEventEntity scheduledEventEntity) {
		this.scheduledEventEntity = scheduledEventEntity;
	}

	public SystmEntity getSystmEntity() {
		return systmEntity;
	}

	public void setSystmEntity(SystmEntity systmEntity) {
		this.systmEntity = systmEntity;
	}

	public ErrorDetectorEntity getErrorDetectorEntity() {
		return errorDetectorEntity;
	}

	public void setErrorDetectorEntity(ErrorDetectorEntity errorDetectorEntity) {
		this.errorDetectorEntity = errorDetectorEntity;
	}

	public ExecutionFlowEntity getExecutionFlowEntity() {
		return executionFlowEntity;
	}

	public void setExecutionFlowEntity(ExecutionFlowEntity executionFlowEntity) {
		this.executionFlowEntity = executionFlowEntity;
	}
	
}
