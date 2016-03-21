package org.reaction.engine.persistence.service;

import javax.annotation.Resource;
import javax.transaction.Transactional;

import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.engine.persistence.converter.CommandsToBeExecutedToEntityConverter;
import org.reaction.engine.persistence.model.CommandsToBeExecutedEntity;
import org.reaction.engine.persistence.repository.CommandsToBeExecutedEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class RepositoryCommandsToBeExecutedService implements CommandsToBeExecutedService {

	
	@Resource
	private CommandsToBeExecutedEntityRepository commandsToBeExecutedEntityRepository;
	@Autowired
	private CommandsToBeExecutedToEntityConverter<CommandsToBeExecuted, CommandsToBeExecutedEntity> commandsToBeExecutedToEntityConverter;
	
	
	@Override
	@Transactional
	public void save(CommandsToBeExecuted d) {
		CommandsToBeExecutedEntity e = commandsToBeExecutedToEntityConverter.convert(d);
		commandsToBeExecutedEntityRepository.save(e);
	}

}
