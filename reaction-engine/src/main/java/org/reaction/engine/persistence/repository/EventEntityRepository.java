package org.reaction.engine.persistence.repository;


import java.util.List;

import org.reaction.engine.persistence.model.EventEntity;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface EventEntityRepository extends JpaRepository<EventEntity, Long> {
	
	@Query(value = "SELECT ee " +
	               "FROM EventEntity ee " +
			       "WHERE ee.successful = true AND " +
	               "ee.endDate in " +
			       "(SELECT MAX(ee.endDate) " +
                   "FROM EventEntity ee LEFT JOIN ee.errorDetectorEntity ese " +
			       "WHERE ese.executionFlowEntity = :executionFlowEntity AND " +
                   "ee.successful is not null AND " +
			       "ee.endDate is not null) " +
                   "ORDER BY ee.id")
	public List<EventEntity> findLatestFinishedEventEntityByExecutionFlow(@Param("executionFlowEntity") ExecutionFlowEntity executionFlowEntity);
	
	
	@Query(value = "SELECT ee " +
                   "FROM EventEntity ee " +
                   "WHERE ee.firstEventArrived in " +
                   "(SELECT MAX(ee.firstEventArrived) " +
                   "FROM EventEntity ee LEFT JOIN ee.errorDetectorEntity ese " +
                   "WHERE ese.executionFlowEntity = :executionFlowEntity AND " +
                   "ee.status = 'WAITING_FOR_OTHERS' AND " +
                   "ee.firstEventArrived is not null) " +
                   "ORDER BY ee.id")
	public List<EventEntity> findLatestEventEntityByExecutionFlow(@Param("executionFlowEntity") ExecutionFlowEntity executionFlowEntity);

	@Query(value =  "SELECT e.* " +
		            "FROM event e " +
		            "WHERE e.id = :id AND " +
		            "e.started = 'false' " +
		            "FOR UPDATE",
            nativeQuery = true)
	public List<EventEntity> getScheduledEventNotBeingExecuted(@Param("id") Long id);


	@Query(value =  "SELECT e.* " +
		            "FROM event e " +
		            "WHERE e.started = 'false' " +
		            "FOR UPDATE",
	 nativeQuery = true)
	public List<EventEntity> getScheduledEventsNotBeingExecuted();

}
