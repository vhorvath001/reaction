package org.reaction.engine.notification.message;

import org.reaction.common.contants.LogLevelEnum;

import lombok.Data;


@Data
public class ReactionWorkerMessage implements NotificationMessage {


	// from org.reaction.worker.call.RestClient.reportEvent(...)
	//	eventMap.put("message", message);
	//	eventMap.put("systmId", systmId);
	//	eventMap.put("logLevel", logLevel == null ? null : logLevel.toString());
	//	eventMap.put("uuid", uuid);
	
	private String message;
	private Long systmId;
	private LogLevelEnum logLevel;
	private String uuid;
	
}
