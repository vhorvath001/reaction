package org.reaction.common.domain;

import org.reaction.common.contants.SystemTypeEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;


@Data
@AllArgsConstructor
@Builder
public class System {


	private Long id;
	private String name;
	private String host;
	private String logPath;
	private String description;
	private SystemTypeEnum type;
	private System parent;
	
}