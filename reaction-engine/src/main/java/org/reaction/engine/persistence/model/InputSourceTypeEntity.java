package org.reaction.engine.persistence.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.reaction.common.contants.DataTypeEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "INPUT_SOURCE_TYPE")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class InputSourceTypeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "id_generator_InputSourceTypeEntity")
	@SequenceGenerator(name="id_generator_InputSourceTypeEntity", sequenceName = "INPUT_SOURCE_TYPE_SQ")
	private Long id;

	@Column(name = "NAME")
	private String name;

	@Column(name = "CODE")
	private String code;

	@Column(name = "DATA_TYPE")
	@Enumerated(EnumType.STRING)
	private DataTypeEnum dataType;
	
	@Column(name = "PATH_TO_ERROR_MESSAGE")
	private String pathToErrorMessage;

	@Column(name = "NAMESPACES")
	private String namespaces;

	@Column(name = "PATH_TO_IDENTIFIERS")
	private String pathToIdentifiers;

}
