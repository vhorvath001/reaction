package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ErrorSourceEntityRepository extends JpaRepository<ErrorSourceEntity, Long> {

	public List<ErrorSourceEntity> findByHost(String host);
	
}
