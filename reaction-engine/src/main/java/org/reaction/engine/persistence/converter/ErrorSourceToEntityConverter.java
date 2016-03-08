package org.reaction.engine.persistence.converter;

import org.reaction.common.domain.ErrorSource;
import org.reaction.engine.persistence.model.ErrorSourceEntity;

public class ErrorSourceToEntityConverter implements SuperConverter<ErrorSource, ErrorSourceEntity> {

	@Override
	public ErrorSourceEntity apply(ErrorSource d) {
		ErrorSourceEntity e = ErrorSourceEntity.builder()
				                               .errorName(d.getErrorName())
				                               .host(d.getHost())
				                               .system(d.getSystem())
				                               .message(d.getMessage()).build();
		return e;
	}

}
