package org.reaction.engine.utils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Calendar;

import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.EventLife;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

public class DefaultErrorHandler implements ErrorHandler {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(DefaultErrorHandler.class);
	
	@Autowired
	private EventService eventService;
	@Autowired
	private EventLifeService eventLifeService;

	
	/* (non-Javadoc)
	 * @see org.reaction.engine.service.ErrorHandlerService#handleError(org.reaction.common.domain.Event, java.lang.Throwable)
	 */
	@Override
	public void handleError(Event event, Throwable t) {
		// if the event hasn't been saved yet then save it
		event.setStatus(EventStatusEnum.FAILED);
		event.setEndDate(Calendar.getInstance());
		event.setSuccessful(false);
		Event savedEvent = eventService.save(event);
		LOGGER.debug("The following Even is saved: \n{}", savedEvent);
		// adding an INTERNAL_ERROR EventLife at the end
		Calendar now = Calendar.getInstance();
		StringWriter sw = new StringWriter();
		t.printStackTrace(new PrintWriter(sw));
		EventLife eventLife = EventLife.builder()
									   .date(now)
									   .event(savedEvent)
									   .errorMessage(sw.toString())
									   .eventStatus(EventStatusEnum.INTERNAL_ERROR).build();
		EventLife savedEventLife = eventLifeService.save( eventLife );
		LOGGER.debug("The following EvenLife is saved: \n{}", savedEventLife);
	}
}
