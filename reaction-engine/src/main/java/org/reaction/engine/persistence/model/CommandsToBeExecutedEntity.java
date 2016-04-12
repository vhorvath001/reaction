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
@Table(name = "COMMANDS_TO_BE_EXECUTED")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CommandsToBeExecutedEntity {

	
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long id;

	@Column(name = "IS_EXECUTED")
	private boolean executed;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EVENT_LIFE_ID")
	private EventLifeEntity eventLifeEntity;

	public Long getId() {
		return id;
	}

	public boolean isExecuted() {
		return executed;
	}

	public EventLifeEntity getEventLifeEntity() {
		return eventLifeEntity;
	}

	public void setExecuted(boolean executed) {
		this.executed = executed;
	}
	
}
