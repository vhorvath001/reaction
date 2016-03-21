package org.reaction.engine.persistence.repository;

import org.reaction.engine.persistence.model.CommandsToBeExecutedEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandsToBeExecutedEntityRepository extends JpaRepository<CommandsToBeExecutedEntity, Long> {

}
