package org.reaction.engine.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.reaction.common.contants.TaskEnum;

import javax.persistence.*;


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
	@Column(name = "OS_PASSWORD")
	private String osPassword;
	@Column(name = "HOST")
	private String host;
	@Column(name = "EXECUTION_TIMEOUT")
	private Integer executionTimeout;
	@Column(name = "INTERNAL_TASK")
	@Enumerated(EnumType.STRING)
	private TaskEnum internalTask;
	@Column(name = "IF_EXPRESSION")
	private String ifExpression;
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
