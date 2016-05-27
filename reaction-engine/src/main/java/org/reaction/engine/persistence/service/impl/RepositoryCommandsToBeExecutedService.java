package org.reaction.engine.persistence.service.impl;

import java.util.List;

import javax.transaction.Transactional;

import org.reaction.common.domain.CommandsToBeExecuted;
import org.reaction.engine.persistence.converter.CommandsToBeExecutedToDomainConverter;
import org.reaction.engine.persistence.converter.CommandsToBeExecutedToEntityConverter;
import org.reaction.engine.persistence.model.CommandsToBeExecutedEntity;
import org.reaction.engine.persistence.repository.CommandsToBeExecutedEntityRepository;
import org.reaction.engine.persistence.service.CommandsToBeExecutedService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class RepositoryCommandsToBeExecutedService implements CommandsToBeExecutedService {

	
	@Autowired
	private CommandsToBeExecutedEntityRepository commandsToBeExecutedEntityRepository;
	@Autowired
	private CommandsToBeExecutedToEntityConverter<CommandsToBeExecuted, CommandsToBeExecutedEntity> commandsToBeExecutedToEntityConverter;
	@Autowired
	private CommandsToBeExecutedToDomainConverter<CommandsToBeExecutedEntity, CommandsToBeExecuted> commandsToBeExecutedToDomainConverter;
	
	
	@Override
	@Transactional
	public void save(CommandsToBeExecuted d) {
		CommandsToBeExecutedEntity e = commandsToBeExecutedToEntityConverter.convert(d);
		CommandsToBeExecutedEntity savedE = commandsToBeExecutedEntityRepository.save(e);
		//return commandsToBeExecutedToDomainConverter.convert(savedE);
	}


	@Override
	@Transactional
	public List<CommandsToBeExecuted> processCommandsToBeExecuted(String host) {
		// executing a SELECT ... FOR UPDATE
		List<CommandsToBeExecutedEntity> commandsToBeExecutedEntities = commandsToBeExecutedEntityRepository.getCommandsToBeExecutedEntityByHost(host);
		// updating the executed to true
		commandsToBeExecutedEntities.stream().forEach(c -> c.setExecuted(true));
		commandsToBeExecutedEntityRepository.save(commandsToBeExecutedEntities);
		// returning the result
		return commandsToBeExecutedToDomainConverter.convertToList(commandsToBeExecutedEntities);
	}

}
