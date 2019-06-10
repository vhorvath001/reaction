package org.reaction.engine.errors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.UNAUTHORIZED)
public class UnauthorizedException extends RuntimeException {


	private static final long serialVersionUID = 36239236674378437L;

	public UnauthorizedException(String text) {
		super(text);
	}

}
