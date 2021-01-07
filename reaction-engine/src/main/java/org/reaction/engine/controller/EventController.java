package org.reaction.engine.controller;

import com.jayway.jsonpath.JsonPathException;
import org.reaction.common.domain.InputSourceType;
import org.reaction.common.exception.ReactionConfigurationException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.errors.ResourceException;
import org.reaction.engine.persistence.service.InputSourceTypeService;
import org.reaction.engine.service.EventProcessingService;
import org.reaction.engine.service.SecurityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.xml.xpath.XPathExpressionException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
public class EventController {

	private static final Logger LOGGER = LoggerFactory.getLogger(EventController.class);
	
	@Autowired
	private EventProcessingService eventProcessingService;
	@Autowired
	private InputSourceTypeService inputSourceTypeService;
	@Autowired
	private SecurityService securityService;

	
	@PostMapping(value = "/notification/event/{inputSourceTypeCode}", 
			     consumes = { MediaType.APPLICATION_XML_VALUE,MediaType.APPLICATION_JSON_VALUE })
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<String> receiveEvent(HttpServletRequest req, @PathVariable String inputSourceTypeCode) {
		String uuid = UUID.randomUUID().toString();
		MDC.put("uuid", uuid);
		LOGGER.info("\n++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++\n"+
	            "An event has just arrived from {} source"+
	            "\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++", inputSourceTypeCode);
		LOGGER.debug("HttpServletRequest: {}", req);
		try {
			String requestBody = StreamUtils.copyToString(req.getInputStream(), StandardCharsets.UTF_8);
			InputSourceType inputSourceType = getInputSourceType(inputSourceTypeCode);
			securityService.check(inputSourceType, req);
			HttpStatus httpStatus = eventProcessingService.process(inputSourceType, requestBody, uuid);
			return new ResponseEntity<>(httpStatus);
		} catch(ResourceException re) {
			LOGGER.error("Exception occurred!", re);
			throw re;
		} catch(ReactionRuntimeException ree) {
			LOGGER.error("Runtime exception occurred!", ree);
			throw new ResourceException(HttpStatus.BAD_REQUEST, ree);
		} catch(XPathExpressionException xee) {
			LOGGER.error("Error occurred when trying to extract from XML!", xee);
			throw new ResourceException(HttpStatus.BAD_REQUEST, "Error occurred when trying to extract from XML!");
		} catch(JsonPathException spe) {
			LOGGER.error("Error occurred when trying to extract from JSON!", spe);
			throw new ResourceException(HttpStatus.BAD_REQUEST, "Error occurred when trying to extract from JSON!");
		} catch(ReactionConfigurationException rce) {
			LOGGER.error("There is a problem with the Reaction Engine's configuration!", rce);
			throw new ResourceException(HttpStatus.INTERNAL_SERVER_ERROR, "There is a problem with the Reaction Engine's configuration!");
		} catch(Exception e) {
			LOGGER.error("Error occurred during the event candidate processing!", e);
			throw new ResourceException(HttpStatus.INTERNAL_SERVER_ERROR, "Error occurred during the event candidate processing!");
		} finally {
			MDC.remove("uuid");
		}
	}


	private InputSourceType getInputSourceType(String inputSourceTypeCode) {
		InputSourceType inputSourceType = inputSourceTypeService.getInputSourceTypeByCode(inputSourceTypeCode);
		if (inputSourceType == null) {
			throw new ReactionRuntimeException(String.format("The input source type '%s' doesn't exist!", inputSourceTypeCode));
		}
		return inputSourceType;
	}

}
