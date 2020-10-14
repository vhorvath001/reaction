package org.reaction.engine.persistence.repository;

import org.reaction.engine.persistence.model.InputSourceTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InputSourceTypeEntityRepository extends JpaRepository<InputSourceTypeEntity, Long> {
	
	public InputSourceTypeEntity findByCode(String code);
	
	
}
