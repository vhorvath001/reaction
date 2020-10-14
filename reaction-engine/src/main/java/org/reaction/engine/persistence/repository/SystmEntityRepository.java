package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.InputSourceTypeEntity;
import org.reaction.engine.persistence.model.SystmEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystmEntityRepository extends JpaRepository<SystmEntity, Long> {
	
	public List<SystmEntity> findByHost(String host);
	
	public List<SystmEntity> findByParent(SystmEntity parent);

	public List<SystmEntity> findByInputSourceTypeEntity(InputSourceTypeEntity inputSourceTypeEntity);
	
}
