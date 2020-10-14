package org.reaction.engine.service.utils;

import java.util.HashMap;
import java.util.Map;

import groovy.transform.builder.Builder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalInputData {
	
	private String errorMessage;
	private Map<String, String> identifiers = new HashMap<>();
	
}
