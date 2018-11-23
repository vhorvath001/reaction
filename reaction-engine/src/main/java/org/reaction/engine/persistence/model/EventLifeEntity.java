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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.reaction.common.contants.EventStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "EVENT_LIFE")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class EventLifeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "id_generator_EventLifeEntity")
	@SequenceGenerator(name="id_generator_EventLifeEntity", sequenceName = "EVENT_LIFE_SQ")
	private Long id;
	
	@Column(name = "EVENT_DATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Calendar eventDate;
	
	@Column(name = "ORDR")
	private Integer order;
	
	// it is the output of the external command after being executed (the last 30 lines only)
	@Column(name = "OUTPUT")
	private String output;
	
	// The extracted value from the OUTPUT (based on the TaskEntity.outputPattern). If no outputPattern exists then it contains the last line of the output
	@Column(name = "EXTRACTED_VALUE")
	private String extractedValue;

	@Column(name = "EXT_COMMAND_SUCCESSFUL")
	private Boolean extCommandSuccesful;

	@Column(name = "STATUS")
	@Enumerated(EnumType.STRING)
	private EventStatusEnum eventStatus;
	
	@Column(name = "HISTORY", length=8000)
	private String history;
	
	@Column(name = "ERROR_MESSAGE")
	private String errorMessage;
	
	@Column(name = "BY_WHOM")
	private String byWhom;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EVENT_ID")
	private EventEntity eventEntity;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "TASK_ID")
	private TaskEntity taskEntity;	

}