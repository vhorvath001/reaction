package org.reaction.engine.persistence.service.impl;

import javax.transaction.Transactional;

import org.reaction.common.domain.InputSourceType;
import org.reaction.engine.persistence.converter.InputSourceTypeToDomainConverter;
import org.reaction.engine.persistence.model.InputSourceTypeEntity;
import org.reaction.engine.persistence.repository.InputSourceTypeEntityRepository;
import org.reaction.engine.persistence.service.InputSourceTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryInputSourceTypeService implements InputSourceTypeService {

	private static final Logger LOGGER = LoggerFactory.getLogger(RepositoryInputSourceTypeService.class);
	
	
	@Autowired
	private InputSourceTypeEntityRepository inputSourceTypeEntityRepository;
	@Autowired
	private InputSourceTypeToDomainConverter<InputSourceTypeEntity, InputSourceType> converter;
	
	
	@Override
	@Transactional
	public InputSourceType getInputSourceTypeByCode(String code) {
		return converter.convert(inputSourceTypeEntityRepository.findByCode(code));
	}
	
}