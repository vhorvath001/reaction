package org.reaction.common.domain;


import org.reaction.common.contants.DataTypeEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class InputSourceType {

	private Long id;
	private String name;
	private String code;
	private DataTypeEnum dataType;
	private String pathToErrorMessage;
	private String namespaces;
	private String pathToIdentifiers;

}
