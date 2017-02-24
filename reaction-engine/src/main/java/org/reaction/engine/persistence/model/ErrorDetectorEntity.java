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
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "ERROR_DETECTOR")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ErrorDetectorEntity {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long id;
	
	@Column(name = "NAME")
	private String name;
	
	@Column(name = "MESSAGE_PATTERN")
	private String messagePattern;
	
	@Column(name = "ACTIVATED")
	private boolean activated;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EXECUTION_FLOW_ID")
	private ExecutionFlowEntity executionFlowEntity;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SYSTM_ID")
	private SystmEntity systmEntity;

}