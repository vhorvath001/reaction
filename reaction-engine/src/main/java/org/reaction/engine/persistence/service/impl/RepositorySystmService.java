package org.reaction.engine.persistence.service.impl;

import java.util.List;

import javax.transaction.Transactional;

import org.reaction.common.domain.Systm;
import org.reaction.engine.persistence.converter.SystmToDomainConverter;
import org.reaction.engine.persistence.model.SystmEntity;
import org.reaction.engine.persistence.repository.SystmEntityRepository;
import org.reaction.engine.persistence.service.SystmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositorySystmService implements SystmService {

	
	@Autowired
	private SystmEntityRepository systmEntityRepository;
	@Autowired
	private SystmToDomainConverter<SystmEntity, Systm> converter;
	
	
	@Override
	@Transactional
	public List<Systm> getSystmByHost(String host) {
		// searching for the systm records in the DB by host
		List<SystmEntity> systms = systmEntityRepository.findByHost(host);
		// convert them to DOs
		return converter.convertToList(systms);
	}
	
}
