package org.reaction.engine.persistence.repository;

import java.util.List;

import org.reaction.engine.persistence.model.ErrorSourceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ErrorSourceEntityRepository extends JpaRepository<ErrorSourceEntity, Long> {

//	@Cacheable(cacheNames = "errorSource", key = "#event.message.concat('-').concat(#event.host)")
//	// TODO refreshing the cache when the DB is modified
//	@Query(value = "SELECT ese " +
//	               "FROM ErrorSourceEntity ese LEFT JOIN ese.systmEntity se " +
//	               "WHERE se.host = :host")
//	public List<ErrorSourceEntity> findByHost(@Param("host") String host);

	
	// TODO
	//@Cacheable(cacheNames = "errorSource", key = "#systmId")
	// TODO refreshing the cache when the DB is modified
	@Query(value = "SELECT ese " +
                   "FROM ErrorSourceEntity ese LEFT JOIN ese.systmEntity se " +
                   "WHERE se.id in :systmIds")
	public List<ErrorSourceEntity> findBySystmIds(@Param("systmIds") List<Long> systmIds);
	
	
	@Query(value = "SELECT ese " +
            	   "FROM ErrorSourceEntity ese LEFT JOIN ese.systmEntity se " +
				   "WHERE se.name = :system AND ese.errorName = :errorName")
	public ErrorSourceEntity findByErrorNameAndSystem(@Param("errorName") String errorName, @Param("system") String system);
	
}
