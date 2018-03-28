package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.ErrorDetectorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ErrorDetectorEntityRepository extends JpaRepository<ErrorDetectorEntity, Long> {

	// TODO
	//@Cacheable(cacheNames = "errorDetector", key = "#systmId")
	// TODO refreshing the cache when the DB is modified
	@Query(value = "SELECT ese " +
                   "FROM ErrorDetectorEntity ese LEFT JOIN ese.systmEntity se " +
                   "WHERE ese.activated = true AND se.id in :systmIds")
	public List<ErrorDetectorEntity> findBySystmIds(@Param("systmIds") List<Long> systmIds);
	
	
//	@Query(value = "SELECT ese " +
//            	   "FROM ErrorDetectorEntity ese LEFT JOIN ese.systmEntity se " +
//				   "WHERE se.name = :system AND ese.name = :errorName")
//	public ErrorDetectorEntity findByNameAndSystem(@Param("errorName") String errorName, @Param("system") String system);
	
}
