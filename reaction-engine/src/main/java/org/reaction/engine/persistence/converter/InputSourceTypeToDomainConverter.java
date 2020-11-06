package org.reaction.engine.persistence.converter;


import org.reaction.common.domain.InputSourceType;
import org.reaction.engine.persistence.model.InputSourceTypeEntity;


public class InputSourceTypeToDomainConverter<A, B> implements SuperConverter<InputSourceTypeEntity, InputSourceType> {


	@Override
	public InputSourceType apply(InputSourceTypeEntity e) {
		if (e == null) {
			return null;
		}
		// setting the basic properties
		InputSourceType inputSourceType = InputSourceType.builder().id(e.getId())
				                                          .name(e.getName())
				                                          .code(e.getCode())
				                                          .dataType(e.getDataType())
				                                          .pathToErrorMessage(e.getPathToErrorMessage())
				                                          .namespaces(e.getNamespaces())
				                                          .pathToIdentifiers(e.getPathToIdentifiers())
														  .enforceSsl(e.getEnforceSsl())
														  .authenticationType(e.getAuthenticationType())
														  .user(e.getUser())
														  .secret(e.getSecret())
				                                          .build();
		return inputSourceType;
	}
	
}
