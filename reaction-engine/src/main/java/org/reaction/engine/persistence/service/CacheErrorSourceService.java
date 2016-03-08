package org.reaction.engine.persistence.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import org.reaction.common.domain.ErrorSource;
import org.reaction.common.domain.Event;
import org.reaction.engine.persistence.converter.SuperConverter;
import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.reaction.engine.persistence.repository.ErrorSourceEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class CacheErrorSourceService {

	
	@Resource
	private ErrorSourceEntityRepository errorSourceEntityRepository;
	@Autowired
	private SuperConverter<ErrorSourceEntity, ErrorSource> converter;

	
	@Cacheable(cacheNames = "errorSource", key = "#event.message.concat('-').concat(#event.host)")
	// TODO refreshing the cache when the DB is modified
	public ErrorSource search(Event event) {
		// querying the database
		List<ErrorSourceEntity> entities = errorSourceEntityRepository.findByHost(event.getHost());
		List<ErrorSource> domains = converter.convertToDomainList(entities);
		// finding the errorSource by regular expression
		List<ErrorSource> errorSources = domains.stream()
				                                .filter(d -> event.getMessage().matches(d.getMessage()))
				                                .collect(Collectors.toList());
		if (errorSources.size() > 1) {
			throw new RuntimeException("More error source records can handle the incoming event!");
		} else if (errorSources.size() == 0) {
			// TODO what should be done if no record is found???
			return null;
		} else {
			// TODO an event has to be started -> storing an EventEntity
			return errorSources.get(0);
		}
	}
	
	
}
