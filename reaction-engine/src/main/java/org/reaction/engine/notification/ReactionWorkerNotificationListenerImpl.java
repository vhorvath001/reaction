package org.reaction.engine.notification;

import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.notification.message.ReactionWorkerMessage;
import org.reaction.engine.persistence.service.WorkerStatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/notification/reaction-worker")
public class ReactionWorkerNotificationListenerImpl extends AbstractNotificationListener<ReactionWorkerMessage> {

    
    private static final Logger LOGGER = LoggerFactory.getLogger(ReactionWorkerNotificationListenerImpl.class);

    
    @Autowired
    private WorkerStatusService workerStatusService;
    
    
	@Override
	@RequestMapping(value = "", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
	public void listen(@RequestBody ReactionWorkerMessage message) throws ReactionExecutionFlowException {
	    MDC.put("uuid", message.getUuid());
	    LOGGER.info("\n++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++\n"+
                    "An event has just arrived from Reacion Worker: \n{}"+
                    "\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++", message);
       
	    // refreshing the status of the specific worker
        workerStatusService.refreshReaderReportEvent(message.getSystmId());
        
	    execute(message, message.getSystmId());
	}

	
}
