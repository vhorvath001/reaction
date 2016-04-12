package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ErrorSourceEntityRepository extends JpaRepository<ErrorSourceEntity, Long> {

	@Cacheable(cacheNames = "errorSource", key = "#event.message.concat('-').concat(#event.host)")
	// TODO refreshing the cache when the DB is modified
	public List<ErrorSourceEntity> findByHost(String host);
	
	public ErrorSourceEntity findByErrorNameAndSystem(String errorName, String system);
	
}
