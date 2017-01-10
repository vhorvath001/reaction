package org.reaction.engine.persistence.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Event;
import org.reaction.common.exception.ReactionWorkflowException;
import org.reaction.engine.persistence.converter.ErrorSourceToDomainConverter;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.model.SystmEntity;
import org.reaction.engine.persistence.repository.ErrorSourceEntityRepository;
import org.reaction.engine.persistence.repository.SystmEntityRepository;
import org.reaction.engine.persistence.service.ErrorSourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryErrorSourceService implements ErrorSourceService {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(RepositoryErrorSourceService.class);
	
	@Autowired
	private ErrorSourceEntityRepository errorSourceEntityRepository;
	@Autowired
	private ErrorSourceToDomainConverter<ErrorSourceEntity, ErrorSource> errorSourceToDomainConverter;
	@Autowired
	private SystmEntityRepository systmEntityRepository;

	
	@Override
	@Transactional
	public ErrorSource search(Event event) throws ReactionWorkflowException {
		// loading the error source records from the database
		//    the error source might be attached to a higher level systm (why? see RepositorySystmService.getSystmByHost)
		//    so query all the systms from LOG_FILE (what exists in event.systmId) to APPLICATION
		List<Long> systmIds = getSystmsFromLowToTop(event);
		LOGGER.trace("The systmIds after calling the method 'getSystmsFromLowToTop': {}\nThe event is {}", 
				systmIds.stream().map(id -> id.toString()).collect(Collectors.joining(", ")), event);
		List<ErrorSource> errorSources = errorSourceToDomainConverter.convertToList( errorSourceEntityRepository.findBySystmIds(systmIds) );
		// finding the errorSource by regular expression
		errorSources = errorSources.stream()
								   .filter(errorSource -> Pattern.compile(errorSource.getMessagePattern()).matcher(event.getMessage()).find() )
								   .collect(Collectors.toList());
		LOGGER.trace("The errorSource found by regexp is: {}", 
				errorSources.stream().map(ErrorSource::toString).collect(Collectors.joining(", ")), event);
		if (errorSources.size() > 1) {
			throw new RuntimeException("More than one error source record can handle the incoming event!");
		} else if (errorSources.size() == 0) {
			LOGGER.info("No ErrorSource record has been found for the incoming event!\n{}", event);
			return null;
		} else {
			return errorSources.get(0); 
		}
	}


	// the worker sends back a low level Systm (LOG_FILE) but we need all the all the Systms that belong to this specific systm
	// so query all the systms from LOG_FILE (what exists in event.systmId) to APPLICATION
	private List<Long> getSystmsFromLowToTop(Event event) {
		List<Long> systmIds = new ArrayList<>();
		systmIds.add(event.getSystmId());
		SystmEntity systmEntity = null;
		do {
			systmEntity = systmEntityRepository.findOne(systmIds.get(systmIds.size()-1));
			if (systmEntity.getParent() != null) {
				systmIds.add(systmEntity.getParent().getId());
			}
		} while(systmEntity.getParent() != null);
		return systmIds;
	}
	
	
}
