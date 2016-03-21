package org.reaction.engine.persistence.model;

import java.util.List;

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
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.reaction.common.contants.LogLevelEnum;

import lombok.Builder;

@Entity
@Table(name = "EVENT")
@Builder
public class EventEntity {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private long id;
	
	@Column(name = "IDENTIFIER")
	private String identifier;
	
	@Column(name = "LOG_LEVEL")
	@Enumerated(EnumType.STRING)
	private LogLevelEnum logLevel;
	
	@Column(name = "MESSAGE")
	private String message;
	
	@Column(name = "HOST")
	private String host;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ERROR_SOURCE_ID")
	private ErrorSourceEntity errorSourceEntity;
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity = EventLifeEntity.class)
	private List<EventLifeEntity> eventLifeEntities;

	
	public long getId() {
		return id;
	}

	public void setId(long id) {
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

	public String getHost() {
		return host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public ErrorSourceEntity getErrorSourceEntity() {
		return errorSourceEntity;
	}

	public void setErrorSourceEntity(ErrorSourceEntity errorSourceEntity) {
		this.errorSourceEntity = errorSourceEntity;
	}

	public List<EventLifeEntity> getEventLifeEntities() {
		return eventLifeEntities;
	}

	public void setEventLifeEntities(List<EventLifeEntity> eventLifeEntities) {
		this.eventLifeEntities = eventLifeEntities;
	}

	
}
