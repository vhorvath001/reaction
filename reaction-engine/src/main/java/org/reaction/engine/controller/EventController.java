package org.reaction.engine.controller;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.xml.xpath.XPathExpressionException;

import org.reaction.common.exception.ReactionConfigurationException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.errors.BadRequestException;
import org.reaction.engine.errors.InternalServerErrorException;
import org.reaction.engine.service.EventProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.jayway.jsonpath.JsonPathException;

@RestController
public class EventController {

	private static final Logger LOGGER = LoggerFactory.getLogger(EventController.class);
	private static final String PARAM_INPUT_SOURCE_TYPE = "inputSourceType";
	
	
	@Autowired
	private EventProcessingService eventProcessingService;

	
	@PostMapping(value = "/notification/event", 
			     consumes = { MediaType.APPLICATION_XML_VALUE,MediaType.APPLICATION_JSON_VALUE })
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<String> receiveEvent(HttpServletRequest req) {
		String uuid = UUID.randomUUID().toString();
		MDC.put("uuid", uuid);
		LOGGER.info("\n++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++\n"+
	            "An event has just arrived from external source"+
	            "\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
		LOGGER.debug("HttpServletRequest: {}", req);
		String inputSourceTypeCode = req.getParameter(PARAM_INPUT_SOURCE_TYPE);
		try {
			if (StringUtils.isEmpty(inputSourceTypeCode)) {
				LOGGER.error("The request doesn't contain the '{}' parameter! The event cannot be processed.", PARAM_INPUT_SOURCE_TYPE);
				throw new BadRequestException(String.format("The request doesn't contain the '%s' parameter! The event cannot be processed.", PARAM_INPUT_SOURCE_TYPE));
			} else {
				try {
					String requestBody = StreamUtils.copyToString(req.getInputStream(), StandardCharsets.UTF_8);
					HttpStatus httpStatus = eventProcessingService.process(inputSourceTypeCode, requestBody, uuid);
					return new ResponseEntity<>(httpStatus);
				} catch(ReactionRuntimeException ree) {
					LOGGER.error("Runtime exception!", ree);
					throw new BadRequestException(ree.getMessage());
				} catch(XPathExpressionException xee) {
					LOGGER.error("Error occured when trying to extract from XML!", xee);
					throw new BadRequestException("Error occured when trying to extract from XML!");
				} catch(JsonPathException spe) {
					LOGGER.error("Error occured when trying to extract from JSON!", spe);
					throw new BadRequestException("Error occured when trying to extract from JSON!");
				} catch(ReactionConfigurationException rce) {
					LOGGER.error("There is a problem with the Reaction Engine's configuration!", rce);
					throw new InternalServerErrorException("There is a problem with the Reaction Engine's configuration! - " + rce.getMessage());
				} catch(Exception e) {
					LOGGER.error("Error occured during the event candidate processing!", e);
					throw new InternalServerErrorException(e.getMessage());
				}
			}
		} finally {
			MDC.remove("uuid");
		}
	}
}
