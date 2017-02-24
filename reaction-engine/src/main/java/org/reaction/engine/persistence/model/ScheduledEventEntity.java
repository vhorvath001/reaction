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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "SCHEDULED_EVENT")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ScheduledEventEntity {

	
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long id;

	@Column(name = "SCHEDULED_START_DATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Calendar scheduledStartDate;
	
	@Column(name = "IS_STARTED")
	private Boolean isStarted;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EVENT_ID")
	private EventEntity eventEntity;

}
