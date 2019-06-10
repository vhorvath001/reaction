package org.reaction.engine.errors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
public class SecurityRuntimeException extends RuntimeException {

	private static final long serialVersionUID = -1472941174428279280L;

	public SecurityRuntimeException(String text) {
		super(text);
	}

	public SecurityRuntimeException(String text, Throwable t) {
		super(text, t);
	}

}
