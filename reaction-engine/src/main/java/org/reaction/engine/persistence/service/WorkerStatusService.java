package org.reaction.engine.persistence.service;

import org.reaction.common.domain.EventLife;

public interface WorkerStatusService {

	void refreshReaderReportEvent(Long systmId);

	void refreshExecutorCheckCommands(String host);

	void refreshExecutorSendCommandResult(EventLife eventLife);

	void refreshReaderRefreshSystems(String host);

}
