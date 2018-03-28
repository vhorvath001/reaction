package org.reaction.engine.errors;

import org.reaction.common.domain.Event;

public interface ErrorHandler {

	void handleError(Event event, Throwable t);

}