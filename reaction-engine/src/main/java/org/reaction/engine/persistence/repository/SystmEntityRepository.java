package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.SystmEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SystmEntityRepository extends JpaRepository<SystmEntity, Long> {
	
	public List<SystmEntity> findByHost(String host);
	
	@Query(value = "SELECT DISTINCT ese.systmEntity " +
	               "FROM ErrorDetectorEntity ese " +
			       "WHERE (ese.systmEntity.host = :host" +
	               //"OR ese.systmEntity.host is null OR ese.systmEntity.host = ''"+
			       ") AND " +
	               "ese.activated = true")
	public List<SystmEntity> findActivatedByHost(@Param("host") String host);
	
	public List<SystmEntity> findByParent(SystmEntity parent);
	
}
