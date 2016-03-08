package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.ErrorSource;
import org.reaction.engine.persistence.model.ErrorSourceEntity;

public class ErrorSourceToDomainConverter implements SuperConverter<ErrorSourceEntity, ErrorSource> {

	@Override
	public ErrorSource apply(ErrorSourceEntity e) {
		ErrorSource d = ErrorSource.builder()
				                   .host(e.getHost())
				                   .errorName(e.getErrorName())
				                   .system(e.getSystem())
				                   .message(e.getMessage()).build();
		return d;
	}


}
