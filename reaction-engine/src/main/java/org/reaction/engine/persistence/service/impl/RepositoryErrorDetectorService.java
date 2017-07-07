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
import org.reaction.engine.persistence.model.SystmEntity;
import org.reaction.engine.persistence.repository.ErrorDetectorEntityRepository;
import org.reaction.engine.persistence.repository.SystmEntityRepository;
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
	private SystmEntityRepository systmEntityRepository;

	
	@Override
	@Transactional
	public ErrorDetector search(Event event) throws ReactionExecutionFlowException {
		// loading the error detector records from the database
		//    the error detector might be attached to a higher level systm (why? see RepositorySystmService.getSystmByHost)
		//    so query all the systms from LOG_FILE (what exists in event.systmId) to APPLICATION
		List<Long> systmIds = getSystmsFromLowToTop(event);
		LOGGER.trace("The systmIds after calling the method 'getSystmsFromLowToTop': {}\nThe event is {}", 
				systmIds.stream().map(id -> id.toString()).collect(Collectors.joining(", ")), event);
		List<ErrorDetector> errorDetectors = errorDetectorToDomainConverter.convertToList( errorDetectorEntityRepository.findBySystmIds(systmIds) );
		// first that error detector has to be used that belongs to the deepest system (e.g. there is an APPLICATION and LOG_LEVEL system and 2 error detectors specified for them 
		//  		-> first check the error detector that belongs to the LOG_LEVEL then...)
		Comparator<ErrorDetector> comparator = (ed1,ed2) -> (  (Integer)systmIds.indexOf(ed1.getSystem().getId())  ).compareTo(  (Integer)systmIds.indexOf( ed2.getSystem().getId())  );
		errorDetectors.sort(comparator);
		// finding the errorDetector by regular expression
		errorDetectors = errorDetectors.stream()
								   .filter(errorDetector -> Pattern.compile(errorDetector.getMessagePattern()).matcher(event.getMessage()).find() )
								   .collect(Collectors.toList());
		// it is a problem if more matching error detectors exist for the same LOG_FILE system (the logic is not sure which one to start) so check it
		//    however it is not a problem if there are more matching error detectors but for different systems (one for LOGFILE and there is another on for APPLICATION)
		//    other scenario : 1 error detector for APPLICATION, 2 for GROUP and 0 for LOG_FILE => throw exception
		long cnt = 0;
		if (errorDetectors.size() > 1) {
			final ErrorDetector first = errorDetectors.get(0);
			cnt = errorDetectors.stream().filter(ed -> ed.getSystem().getId().longValue() == first.getSystem().getId()).count();
		}
		if (cnt > 1) {
			throw new RuntimeException("More than one error detector records (for the system '"+errorDetectors.get(0).getSystem().getName()+"') can handle the incoming event so not sure which one should be used!");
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
	public List<ErrorDetector> getErrorDetectorsBySystemdIds(List<Long> systmIds) {
		return errorDetectorToDomainConverter.convertToList( errorDetectorEntityRepository.findBySystmIds(systmIds) );
	}
	
	
	@Override
	@Transactional
	public ErrorDetector getErrorDetectorById(Long id) {
		return errorDetectorToDomainConverter.convert( errorDetectorEntityRepository.findOne(id) );
	}

	
	// the worker sends back a low level Systm (LOG_FILE) but we need all the all the Systms that belong to this specific systm
	// so query all the systms from LOG_FILE (what exists in event.systmId) to APPLICATION
	private List<Long> getSystmsFromLowToTop(Event event) {
		List<Long> systmIds = new ArrayList<>();
		systmIds.add(event.getSystmId());
		SystmEntity systmEntity = null;
		do {
			systmEntity = systmEntityRepository.findOne(systmIds.get(systmIds.size()-1));
			if (systmEntity == null) {
				throw new ReactionRuntimeException("The system id '" + systmIds.get(systmIds.size()-1) + "' doesn't exist!");
			}
			if (systmEntity.getParent() != null) {
				systmIds.add(systmEntity.getParent().getId());
			}
		} while(systmEntity.getParent() != null);
		return systmIds;
	}
	
	
//	public static void main(String[] args) {
//		List<Long> systmIds = Arrays.asList(3l, 0l, 5l);
//		
//		List<ErrorDetector> errorDetectors = Arrays.asList(
//				ErrorDetector.builder().system(Systm.builder().id(5l).build()).build(),
//				ErrorDetector.builder().system(Systm.builder().id(3l).build()).build(),
//				ErrorDetector.builder().system(Systm.builder().id(0l).build()).build()
//				);
//		Comparator<ErrorDetector> comparator = (ed1,ed2) -> (  (Integer)systmIds.indexOf(ed1.getSystem().getId())  ).compareTo(  (Integer)systmIds.indexOf( ed2.getSystem().getId())  );
//		errorDetectors.sort(comparator);
//		System.out.println(errorDetectors);
//	}
}
