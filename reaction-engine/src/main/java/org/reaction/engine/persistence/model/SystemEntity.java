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

import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.contants.SystemTypeEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "ERROR_SOURCE")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SystemEntity {

	
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long id;

	@Column(name = "NAME")
	private String name;
	
	@Column(name = "HOST")
	private String host;

	@Column(name = "LOG_PATH")
	private String logPath;

	@Column(name = "DESCRIPTION")
	private String description;

	// the values are SERVER (the lowest level), GROUP, SYSTEM (the highest level)
	@Column(name = "TYP")
	@Enumerated(EnumType.STRING)
	private SystemTypeEnum type;

	// a hierarchy can be built (e.g. Melius is the highest level -> SYSTEM) and it has 4 servers (SERVER)
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PARENT_ID")
	private SystemEntity parent;

}
