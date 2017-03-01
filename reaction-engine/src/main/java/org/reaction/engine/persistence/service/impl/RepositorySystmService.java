package org.reaction.engine.persistence.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.reaction.common.contants.SystemTypeEnum;
import org.reaction.common.domain.Systm;
import org.reaction.engine.persistence.converter.SystmToDomainConverter;
import org.reaction.engine.persistence.model.SystmEntity;
import org.reaction.engine.persistence.repository.SystmEntityRepository;
import org.reaction.engine.persistence.service.SystmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositorySystmService implements SystmService {

	private static final Logger LOGGER = LoggerFactory.getLogger(RepositorySystmService.class);
	
	
	@Autowired
	private SystmEntityRepository systmEntityRepository;
	@Autowired
	private SystmToDomainConverter<SystmEntity, Systm> converter;
	
	
	@Override
	@Transactional
	public List<Systm> getSystmByHost(String host) {
		// searching for the systm records in the DB by host
		List<Systm> systms = converter.convertToList( systmEntityRepository.findActivatedByHost(host) );
		LOGGER.trace("The following systms were found: \n{}", systms.stream().map(Systm::toString).collect(Collectors.joining("\n")));
		// there is a hierarchy in Systm => the LOG_FILE SystemTypeEnum Systm DOs have to be sent back but it is possible that 2 or more LOG_FILE Systms inherit 
		//      the host (or other properties) value from a GROUP or APPLICATION Systm
		// 'Melius (APPLICATION)'  ->  'Melius / soa_server1 (GROUP)'  ->  'Melius / soa_server1 / out file (LOG_FILE)'
		//                                                             ->  'Melius / soa_server1 / log file (LOG_FILE)'
		// the host is set on 'Melius / soa_server1 (GROUP)'
		List<Systm> logFiles = systms.stream().filter(s -> s.getType().equals(SystemTypeEnum.LOG_FILE)).collect(Collectors.toList());
		LOGGER.trace("The following systm are LOG_FILEs: \n{}", logFiles.stream().map(Systm::toString).collect(Collectors.joining("\n")));
		logFiles.addAll(
				dig( systms.stream().filter(s -> !s.getType().equals(SystemTypeEnum.LOG_FILE)).collect(Collectors.toList()) )
		);
		// convert them to DOs
		return logFiles;
	}
	
	
	@Override
	@Transactional
	public SystmEntity getSystmEntity(Long systmId) {
		return systmEntityRepository.getOne(systmId);
	}
	
	
	private List<Systm> dig(List<Systm> systms) {
		LOGGER.trace("The method 'dig' is called for the following systms: \n{}", systms.stream().map(Systm::toString).collect(Collectors.joining("\n")));
		List<Systm> children = new ArrayList<>();
		if (systms != null && systms.size() > 0) {
			// the systms list contains not LOG_FILE Systems only so find all their children and put them in the children list
			// the children have to inherit properties from their parent if the property is null
			for (Systm s : systms) {
				List<Systm> childrenSystms = converter.convertToList(systmEntityRepository.findByParent( SystmEntity.builder().id(s.getId()).build() ));
				fillIfNull(childrenSystms, s);
				children.addAll(childrenSystms);
			}
			LOGGER.trace("The systm list contains not LOG_FILE Systems only so find all their children and put them in the children list, the children are\n{}", 
					children.stream().map(Systm::toString).collect(Collectors.joining("\n")));
			// if a child is a LOG_FILE then the dig(...) method doesn't have to be be called for it but only put them to the logFiles list to be retrieved
			List<Systm> logFiles = children.stream().filter(s -> s.getType().equals(SystemTypeEnum.LOG_FILE)).collect(Collectors.toList());
			// call the dig(...) method for the not LOG_FILE Systms and and the result to the logFiles list
			logFiles.addAll(
					dig( children.stream().filter(s -> !s.getType().equals(SystemTypeEnum.LOG_FILE)).collect(Collectors.toList()) )
			);
			LOGGER.trace("The method 'dig' returns the following list:\n{}", logFiles.stream().map(Systm::toString).collect(Collectors.joining(", ")));
			return logFiles;
		} else {
			LOGGER.trace("The method 'dig' returns an empty list.");
			return new ArrayList<>();
		}
	}


	// the children systems have to inherit properties from their parent if their properties are null
	private void fillIfNull(List<Systm> childrenSystms, Systm parentSystm) {
		childrenSystms.stream().forEach( childSystm -> {
			if (childSystm.getHost() == null) {
				childSystm.setHost(parentSystm.getHost());
			}
			if (childSystm.getLogHeaderPattern() == null) {
				childSystm.setLogHeaderPattern(parentSystm.getLogHeaderPattern());
			}
			if (childSystm.getLogLevel() == null) {
				childSystm.setLogLevel(parentSystm.getLogLevel());
			}
			if (childSystm.getLogPath() == null) {
				childSystm.setLogPath(parentSystm.getLogPath());
			}
		});
	}


}