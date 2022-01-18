package org.reaction.engine.persistence.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.converter.ErrorDetectorToDomainConverter;
import org.reaction.engine.persistence.model.ErrorDetectorEntity;
import org.reaction.engine.persistence.model.EventSourceEntity;
import org.reaction.engine.persistence.repository.ErrorDetectorEntityRepository;
import org.reaction.engine.persistence.repository.EventSourceEntityRepository;
import org.reaction.engine.persistence.service.ErrorDetectorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryErrorDetectorService implements ErrorDetectorService {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(RepositoryErrorDetectorService.class);
	
	@Autowired
	private ErrorDetectorEntityRepository errorDetectorEntityRepository;
	@Autowired
	private ErrorDetectorToDomainConverter<ErrorDetectorEntity, ErrorDetector> errorDetectorToDomainConverter;
	@Autowired
	private EventSourceEntityRepository eventSourceEntityRepository;

	
	@Override
	@Transactional
	public ErrorDetector search(Event event) throws ReactionExecutionFlowException {
		// loading the error detector records from the database
		//    the error detector might be attached to a higher level eventSource (why? see RepositoryEventSourceService.getEventSourceByHost)
		//    so get all the eventSources starting from ITEM (what exists in event.eventSourceId) to top-level GROUP
		List<Long> eventSourceIds = getEventSourcesFromBottomToTop(event.getEventSourceId());
		LOGGER.trace("The eventSourceIds after calling the method 'getEventSourcesFromLowToTop': {}\nThe event is {}",
				eventSourceIds.stream().map(id -> id.toString()).collect(Collectors.joining(", ")), event);
		List<ErrorDetector> errorDetectors = errorDetectorToDomainConverter.convertToList( errorDetectorEntityRepository.findByEventSourceIds(eventSourceIds) );
		// first that error detector has to be used that belongs to the deepest eventSource (e.g. there is an top level GROUP and LOG_LEVEL eventSource and 2 error detectors specified for them
		//  		-> first check the error detector that belongs to the LOG_LEVEL then...)
		Comparator<ErrorDetector> comparator = (ed1,ed2) -> (  (Integer)eventSourceIds.indexOf(ed1.getEventSource().getId())  ).compareTo(  (Integer)eventSourceIds.indexOf( ed2.getEventSource().getId())  );
		errorDetectors.sort(comparator);
		// finding the errorDetector by regular expression
		errorDetectors = errorDetectors.stream().filter(errorDetector -> Pattern.compile(errorDetector.getMessagePattern()).matcher(event.getMessage()).find() )
								                .collect(Collectors.toList());
		// it is a problem if more matching error detectors exist for the same ITEM eventSource (the logic is not sure which one to start) so check it
		//    however it is not a problem if there are more matching error detectors but for different eventSources (one for LOGFILE and there is another on for top level GROUP)
		//    other scenario : 1 error detector for top level GROUP, 2 for GROUP and 0 for ITEM => throw exception
		long cnt = 0;
		if (errorDetectors.size() > 1) {
			final ErrorDetector first = errorDetectors.get(0);
			cnt = errorDetectors.stream().filter(ed -> ed.getEventSource().getId().longValue() == first.getEventSource().getId()).count();
		}
		if (cnt > 1) {
			LOGGER.error("More than one error detector records can handle the incoming event so not sure which one should be used!\nThe error detectors in question:{}\nThe log entry that triggered the event: {}", 
					errorDetectors.stream().map(ed -> ed.getName()).collect(Collectors.joining(", ")), event.getMessage());
			throw new RuntimeException("More than one error detector records can handle the incoming event so not sure which one should be used! Please check the log for details.");
		}
		LOGGER.trace("The error detector found by regexp is:\n{}", errorDetectors.stream().map(ErrorDetector::toString).collect(Collectors.joining("\n")), event);
		if (errorDetectors.size() == 0) {
			LOGGER.info("No ErrorDetector record has been found for the incoming event!\n{}", event);
			return null;
		} else {
			return errorDetectors.get(0); 
		}
	}


	@Override
	@Transactional
	public List<ErrorDetector> getErrorDetectorsByEventSourcedIds(List<Long> eventSourceIds) {
		return errorDetectorToDomainConverter.convertToList( errorDetectorEntityRepository.findByEventSourceIds(eventSourceIds) );
	}
	
	
	@Override
	@Transactional
	public ErrorDetector getErrorDetectorById(Long id) {
		return errorDetectorToDomainConverter.convert( errorDetectorEntityRepository.findOne(id) );
	}

	
	// the worker sends back a low level EventSource (ITEM) but we need all the all the EventSources that belong to this specific eventSource
	// so query all the eventSources from ITEM (what exists in event.eventSourceId) to top level GROUP
	private List<Long> getEventSourcesFromBottomToTop(Long eventSourceId) {
		List<Long> eventSourceIds = new ArrayList<>();
		eventSourceIds.add(eventSourceId);
		EventSourceEntity eventSourceEntity = null;
		do {
			eventSourceEntity = eventSourceEntityRepository.findOne(eventSourceIds.get(eventSourceIds.size()-1));
			if (eventSourceEntity == null) {
				throw new ReactionRuntimeException("The event source id '" + eventSourceIds.get(eventSourceIds.size()-1) + "' doesn't exist!");
			}
			if (eventSourceEntity.getParent() != null) {
				eventSourceIds.add(eventSourceEntity.getParent().getId());
			}
		} while(eventSourceEntity.getParent() != null);
		return eventSourceIds;
	}
	
}
