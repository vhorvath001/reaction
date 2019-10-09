package org.reaction.engine.notification;

import org.reaction.common.contants.NotificationSourceEnum;
import org.reaction.common.domain.Systm;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.engine.notification.message.SplunkMessage;
import org.reaction.engine.persistence.service.SystmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(value = "/notification/splunk")
public class SplunkNotificationListenerImpl extends AbstractNotificationListener<SplunkMessage> {

    
    private static final Logger LOGGER = LoggerFactory.getLogger(SplunkNotificationListenerImpl.class);
    
    
    @Autowired
    private SystmService systmService;
	
	@Override
	@RequestMapping(value = "", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
	public void listen(SplunkMessage message) throws ReactionExecutionFlowException {
        MDC.put("uuid", message.getUuid());
        LOGGER.info("\n++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++\n"+
                    "An event has just arrived from Splunk: \n{}"+
                    "\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++", message);

        // get the system by the 'app' element of SplunkMessage 
        Systm systm = systmService.getSystmByThirdPartyMonitoringIdAndNotificationSource(message.getApp(), NotificationSourceEnum.SPLUNK);
        
        execute(message, systm.getId());
	}


}
