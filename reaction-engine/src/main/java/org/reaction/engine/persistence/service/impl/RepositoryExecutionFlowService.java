package org.reaction.engine.persistence.service.impl;

import javax.transaction.Transactional;

import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.ExecutionFlow;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.persistence.converter.ExecutionFlowToDomainConverter;
import org.reaction.engine.persistence.converter.ExecutionFlowToEntityConverter;
import org.reaction.engine.persistence.model.ErrorDetectorEntity;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;
import org.reaction.engine.persistence.repository.ErrorDetectorEntityRepository;
import org.reaction.engine.persistence.repository.ExecutionFlowEntityRepository;
import org.reaction.engine.persistence.service.ExecutionFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RepositoryExecutionFlowService implements ExecutionFlowService {

	
	@Autowired
	private ErrorDetectorEntityRepository errorDetectorEntityRepository;
	@Autowired
	private ExecutionFlowEntityRepository executionFlowEntityRepository;
	@Autowired
	private ExecutionFlowToDomainConverter<ExecutionFlowEntity, ExecutionFlow> executionFlowToDomainConverter;
	@Autowired
	private ExecutionFlowToEntityConverter<ExecutionFlow, ExecutionFlowEntity> executionFlowToEntityConverter;
	
	
	@Override
	@Transactional
	public ExecutionFlow getExecutionFlow(ErrorDetector errorDetector) throws ReactionExecutionFlowException {
		// searching for the executionFlow in the DB
		ErrorDetectorEntity errorDetectorEntity = errorDetectorEntityRepository.findByNameAndSystem(errorDetector.getName(), errorDetector.getSystem().getName());
		if (errorDetectorEntity.getExecutionFlowEntity() == null) {
			throw new ReactionExecutionFlowException("The ErrorDetector entity doesn't have a joined ExecutionFlow entity!");
		}
		ExecutionFlow executionFlow = executionFlowToDomainConverter.convert(errorDetectorEntity.getExecutionFlowEntity());
		
		return executionFlow;
	}


	@Override
	@Transactional
	public ExecutionFlow getExecutionFlow(Long executionFlowId) throws ReactionExecutionFlowException {
		ExecutionFlowEntity entity = executionFlowEntityRepository.getOne(executionFlowId);
		return executionFlowToDomainConverter.convert(entity);
	}


	@Override
	public void save(ExecutionFlow executionFlow) {
		ExecutionFlowEntity entity = executionFlowToEntityConverter.convert(executionFlow);
		executionFlowEntityRepository.save(entity);
	}
	
}
