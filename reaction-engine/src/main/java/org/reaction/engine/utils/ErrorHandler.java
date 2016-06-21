package org.reaction.engine.utils;

import org.reaction.common.domain.Event;

public interface ErrorHandler {

	void handleError(Event event, Throwable t);

}