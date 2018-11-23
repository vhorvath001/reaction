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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.reaction.common.contants.OperationEnum;
import org.reaction.common.contants.TaskEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "TASK")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "id_generator_TaskEntity")
	@SequenceGenerator(name="id_generator_TaskEntity", sequenceName = "TASK_SQ")
	private Long id;

	@Column(name = "NAME")
	private String name;

	@Column(name = "ORDR")
	private Integer order;
	
	@Column(name = "COMMAND")
	private String command;
	
	@Column(name = "OS_USER")
	private String osUser;

	@Column(name = "HOST")
	private String host;
	
	@Column(name = "INTERNAL_TASK")
	@Enumerated(EnumType.STRING)
	private TaskEnum internalTask;
	
	@Column(name = "IF_OPERATION")
	@Enumerated(EnumType.STRING)
	private OperationEnum ifOperation;

	@Column(name = "IF_VALUE")
	private String ifValue;

	@Column(name = "IF_VALUE_NUMBER")
	private Boolean ifValueNumber;

	@Column(name = "OUTPUT_PATTERN")
	private String outputPattern;
	
	@Column(name = "MAIL_RECIPIENTS")
	private String mailRecipients;

	@Column(name = "MAIL_SUBJECT")
	private String mailSubject;

	@Column(name = "MAIL_CONTENT")
	private String mailContent;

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

}
