package org.reaction.engine.persistence.service.impl;

import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.contants.SystemTypeEnum;
import org.reaction.common.domain.InputSourceType;
import org.reaction.common.domain.MaintenanceWindow;
import org.reaction.common.domain.Systm;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.converter.InputSourceTypeToEntityConverter;
import org.reaction.engine.persistence.converter.SystmToDomainConverter;
import org.reaction.engine.persistence.model.InputSourceTypeEntity;
import org.reaction.engine.persistence.model.SystmEntity;
import org.reaction.engine.persistence.repository.SystmEntityRepository;
import org.reaction.engine.persistence.service.SystmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RepositorySystmService implements SystmService {

	private static final Logger LOGGER = LoggerFactory.getLogger(RepositorySystmService.class);
	
	
	@Autowired
	private SystmEntityRepository systmEntityRepository;
	@Autowired
	private SystmToDomainConverter<SystmEntity, Systm> systmToDomainConverter;
	@Autowired
	private InputSourceTypeToEntityConverter<InputSourceType, InputSourceTypeEntity> inputSourceTypeToEntityConverter;
	
	
	@Override
	@Transactional
	public List<Systm> getSystmByHost(String host) {
		LOGGER.debug("getSystmByHost");
		// searching for the systm records in the DB by host
		List<Systm> systms = systmToDomainConverter.convertToList( systmEntityRepository.findByHost(host) );
		LOGGER.trace("The following systms were found: \n{}", systms.stream().map(Systm::toString).collect(Collectors.joining("\n")));
		// there is a hierarchy in Systm => the LOG_FILE SystemTypeEnum Systm DOs have to be sent back but it is possible that 2 or more LOG_FILE Systms inherit 
		//      the host (or other properties) value from a GROUP or APPLICATION Systm
		// 'Melius (APPLICATION)'  ->  'Melius / soa_server1 (GROUP)'  ->  'Melius / soa_server1 / out file (LOG_FILE)'
		//                                                             ->  'Melius / soa_server1 / log file (LOG_FILE)'
		// the host is set on 'Melius / soa_server1 (GROUP)'
		List<Systm> logFiles = systms.stream().filter(s -> s.getType().equals(SystemTypeEnum.LOG_FILE)).collect(Collectors.toList());
		// fill the null values from the parent (or from the parent of their parent, etc.)
		fillIfNull(logFiles);
		LOGGER.trace("The following systm are LOG_FILEs: \n{}", logFiles.stream().map(Systm::toString).collect(Collectors.joining("\n")));
		logFiles.addAll(
				dig( systms.stream().filter(s -> !s.getType().equals(SystemTypeEnum.LOG_FILE)).collect(Collectors.toList()) )
		);
		return logFiles;
	}
	
	
	@Override
	@Transactional
	public List<Systm> getSystmByInputSourceType(InputSourceType inputSourceType) {
		LOGGER.debug("getSystmByInputSourceType");
		// searching for the systm records in the DB by inputSourceType
		List<Systm> systms = systmToDomainConverter.convertToList( systmEntityRepository.findByInputSourceTypeEntity(inputSourceTypeToEntityConverter.convert(inputSourceType)) );
		LOGGER.trace("The following systms were found: \n{}", systms.stream().map(Systm::toString).collect(Collectors.joining("\n")));
		// extraction the lowest level systems
		List<Systm> logFiles = systms.stream().filter(s -> s.getType().equals(SystemTypeEnum.LOG_FILE)).collect(Collectors.toList());
		// fill the null values from the parent (or from the parent of their parent, etc.)
		fillIfNull(logFiles);
		LOGGER.trace("The following systms are LOG_FILEs: \n{}", logFiles.stream().map(Systm::toString).collect(Collectors.joining("\n")));
		logFiles.addAll(
				dig( systms.stream().filter(s -> !s.getType().equals(SystemTypeEnum.LOG_FILE)).collect(Collectors.toList()) )
		);
		LOGGER.trace("The log file systems before filtering are {}.", logFiles);
		LOGGER.trace("The filter inputSourceType is {}.", inputSourceType);
		systms = logFiles.stream().filter(s -> s.getInputSourceType().getCode().equals(inputSourceType.getCode())).collect(Collectors.toList());
		LOGGER.debug("The found systems are {}.", systms);
		return systms;
	}

	
	@Override
	@Transactional
	public SystmEntity getSystmEntity(Long systmId) {
		return systmEntityRepository.getOne(systmId);
	}
	
	
	@Override
	@Transactional
	public Systm getSystm(Long systmId) {
		return systmToDomainConverter.convert(systmEntityRepository.getOne(systmId));
	}

	
	@Override
	@Transactional
	public Systm getSystmAndFillProperties(Long systmId) {
		Systm systm = systmToDomainConverter.convert(systmEntityRepository.getOne(systmId));
		if (systm == null) {
			return null;
		} else {
			fillIfNull(systm);
			return systm;
		}
	}


	private List<Systm> dig(List<Systm> notLogFiles) {
		LOGGER.trace("The method 'dig' is called for the following NOT log file systms: \n{}", notLogFiles.stream().map(Systm::toString).collect(Collectors.joining("\n")));
		List<Systm> children = new ArrayList<>();
		if (notLogFiles != null && notLogFiles.size() > 0) {
			// the notLogFiles list contains not LOG_FILE Systems only so find all their children and put them in the children list
			// the children have to inherit properties from their parent if the property is null
			for (Systm s : notLogFiles) {
				List<Systm> childrenSystms = systmToDomainConverter.convertToList(systmEntityRepository.findByParent( SystmEntity.builder().id(s.getId()).build() ));
				children.addAll(childrenSystms);
			}
			LOGGER.trace("The systm list contains not LOG_FILE Systems only so find all their children and put them in the children list, the children are\n{}", 
					children.stream().map(Systm::toString).collect(Collectors.joining("\n")));
			// if a child is a LOG_FILE then the dig(...) method doesn't have to be be called for it but only put them to the logFiles list to be retrieved
			List<Systm> logFiles = children.stream().filter(s -> s.getType().equals(SystemTypeEnum.LOG_FILE)).collect(Collectors.toList());
			// fill the null values from the parent (or from the parent of their parent, etc.)
			fillIfNull(logFiles);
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


	// the children systems have to inherit properties from their parent (or from the parent of their parent, etc.) if one of their properties is null
	private void fillIfNull(List<Systm> systms) {
		systms.stream().forEach( systm -> fillIfNull(systm) );
	}


	private void fillIfNull(Systm systm) {
		LOGGER.trace("fillIfNull - systm:\n{}", systm);
		if (systm.getInputSourceType() == null) {
			systm.setInputSourceType(getInputSourceTypeFromParentSystm(systm.getParent()));
		}
		if (systm.getInputSourceType().getCode().equals("REACTION-WORKER")) {
			Boolean logHeaderPatternEnabled = systm.getLogHeaderPatternEnabled();
			if (systm.getHost() == null || systm.getHost().length() == 0) {
				systm.setHost(getHostFromParentSystm(systm.getParent()));
			}
			if (systm.getLogHeaderPatternEnabled() == null) {
				logHeaderPatternEnabled = getLogHeaderPatternEnabledFromParentSystm(systm.getParent());
				systm.setLogHeaderPatternEnabled(logHeaderPatternEnabled);
			}
			if (systm.getLogHeaderPattern() == null || systm.getLogHeaderPattern().length() == 0) {
				String logHeaderPattern = getLogHeaderPatternFromParentSystm(systm.getParent());
				// only throw exception if the logHeaderPatternEnabled is true but the logHeaderPattern is null
				if (logHeaderPatternEnabled && logHeaderPattern == null) {
					throw new ReactionRuntimeException("The LogHeaderPattern is enabled and LogHeaderPattern value is not defined!");
				}
				systm.setLogHeaderPattern(logHeaderPattern);
			}
			if (systm.getLogLevel() == null) {
				LogLevelEnum logLevel = getLogLevelFromParentSystm(systm.getParent());
				// only throw exception if the logHeaderPatternEnabled is true but the logLevel is null
				if (logHeaderPatternEnabled && logLevel == null) {
					throw new ReactionRuntimeException("The LogHeaderPattern is enabled and logLevel value is not defined!");
				}
				systm.setLogLevel(logLevel);
			}
			if (systm.getLogPath() == null || systm.getLogPath().length() == 0) {
				systm.setLogPath(getLogPathFromParentSystm(systm.getParent()));
			}
		} else {
			if (StringUtils.isEmpty(systm.getIdentifiers()) || "[]".equals(systm.getIdentifiers().replace(" ", ""))) {
				systm.setIdentifiers(getIdentifiersFromParentSystm(systm.getParent()));
			}
		}
		if (systm.getMaintenanceWindow().isEmpty()) {
			systm.setMaintenanceWindow(getMaintenanceWindowFromParentSystm(systm.getParent()));
		}
	}
	
	
	private String getIdentifiersFromParentSystm(Systm parent) {
		if (parent == null) {
			throw new ReactionRuntimeException("The identifiers is not defined!");
		}
		return StringUtils.isEmpty(parent.getIdentifiers()) || "{}".equals(parent.getIdentifiers().replace(" ", "")) ? getIdentifiersFromParentSystm(parent.getParent()) : parent.getIdentifiers();
	}


	private InputSourceType getInputSourceTypeFromParentSystm(Systm parent) {
		if (parent == null) {
			throw new ReactionRuntimeException("The input source type is not defined!");
		}
		return parent.getInputSourceType() == null ? getInputSourceTypeFromParentSystm(parent.getParent()) : parent.getInputSourceType();
	}


	private Boolean getLogHeaderPatternEnabledFromParentSystm(Systm parent) {
		if (parent == null) {
			throw new ReactionRuntimeException("The log header pattern enabled value is not defined!");
		}
		return parent.getLogHeaderPatternEnabled() == null ? getLogHeaderPatternEnabledFromParentSystm(parent.getParent()) : parent.getLogHeaderPatternEnabled();
	}

	private String getHostFromParentSystm(Systm parent) {
		if (parent == null) {
			throw new ReactionRuntimeException("The host value is not defined!");
		}
		return parent.getHost() == null ? getHostFromParentSystm(parent.getParent()) : parent.getHost();
	}

	private String getLogHeaderPatternFromParentSystm(Systm parent) {
		if (parent == null) {
			return null;
		}
		return parent.getLogHeaderPattern() == null ? getLogHeaderPatternFromParentSystm(parent.getParent()) : parent.getLogHeaderPattern();
	}

	private LogLevelEnum getLogLevelFromParentSystm(Systm parent) {
		if (parent == null) {
			return null;
		}
		return parent.getLogLevel() == null ? getLogLevelFromParentSystm(parent.getParent()) : parent.getLogLevel();
	}

	private String getLogPathFromParentSystm(Systm parent) {
		if (parent == null) {
			throw new ReactionRuntimeException("The LogPath value is not defined!");
		}
		return parent.getLogPath() == null ? getLogPathFromParentSystm(parent.getParent()) : parent.getLogPath();
	}

	private MaintenanceWindow getMaintenanceWindowFromParentSystm(Systm parent) {
		if (parent == null) {
			return null;
		}
		return parent.getMaintenanceWindow().isEmpty() ? getMaintenanceWindowFromParentSystm(parent.getParent()) : parent.getMaintenanceWindow();
	}

}