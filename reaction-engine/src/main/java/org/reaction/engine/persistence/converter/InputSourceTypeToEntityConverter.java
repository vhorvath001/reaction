package org.reaction.engine.persistence.converter;


import org.reaction.common.domain.InputSourceType;
import org.reaction.engine.persistence.model.InputSourceTypeEntity;


public class InputSourceTypeToEntityConverter<A, B> implements SuperConverter<InputSourceType, InputSourceTypeEntity> {


	@Override
	public InputSourceTypeEntity apply(InputSourceType e) {
		if (e == null) {
			return null;
		}
		// setting the basic properties
		return InputSourceTypeEntity.builder().id(e.getId())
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
	}
	
}
