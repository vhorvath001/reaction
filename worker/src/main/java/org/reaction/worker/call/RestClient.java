package org.reaction.worker.call;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.dto.SystmWithErrorDetectorPattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

public class RestClient {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(RestClient.class);
	
			
	@Value("${network.localhost_name}")
	private String host;
	
	@Value("${rest_call.engine_endpoint}")
	private String engineEndpoint;

	private RestTemplate restTemplate;
	
	
	public List<Map<String, String>> getCommands() {
		try {
			// building the request
			HttpEntity<?> requestEntity = buildRequestEntity(null);
			
			// calling the REST
			String url = engineEndpoint + "/" + "worker/command/" + host;
			LOGGER.debug("Calling the GET REST service on '{}'. The request is '{}'.", url, requestEntity);
			ResponseEntity<List<Map<String, String>>> responseEntity = restTemplate.exchange(url, 
																						     HttpMethod.POST, 
																						     requestEntity, 
																						     new ParameterizedTypeReference<List<Map<String, String>>>() {} );
			LOGGER.debug("REST is called, the response is '{}'.", responseEntity);
			
			return responseEntity.getBody();
		} catch(ResourceAccessException|HttpClientErrorException|HttpServerErrorException e) {
			LOGGER.error("Warning! The server cannot be called!", e);
			return new ArrayList<>();
		} catch(Exception e) {
			LOGGER.error("Unknown error!", e);
			return new ArrayList<>();
		}
	}

	
	public List<SystmWithErrorDetectorPattern> getSystms() {
		try {
			// building the request
			HttpEntity<?> requestEntity = buildRequestEntity(null);
			
			// calling the REST
			String url = engineEndpoint + "/" + "worker/system/" + host;
			LOGGER.debug("Calling the GET REST service on '{}'. The request is '{}'.", url, requestEntity);
			ResponseEntity<List<SystmWithErrorDetectorPattern>> responseEntity = restTemplate.exchange(url, 
																			   HttpMethod.GET, 
																			   requestEntity, 
																			   new ParameterizedTypeReference<List<SystmWithErrorDetectorPattern>>() {});
			LOGGER.debug("REST is called, the response is '{}'.", responseEntity);
			
			return responseEntity.getBody();
		} catch(ResourceAccessException|HttpClientErrorException|HttpServerErrorException e) {
			LOGGER.error("Warning! The server cannot be called!", e);
			return null;
		} catch(Exception e) {
			LOGGER.error("Unknown error!", e);
			return null;
		}
	}


	public void sendResult(String eventLifeId, Boolean successful, String output, String extractedValue) {
		// building the request
		Map<String, Object> commandResult = new HashMap<>();
		commandResult.put("eventLifeId", eventLifeId);
		commandResult.put("output", output);
		commandResult.put("extractedValue", extractedValue);
		commandResult.put("successful", successful);
		HttpEntity<?> requestEntity = buildRequestEntity(commandResult);
		
		// calling the REST
		String url = engineEndpoint + "/" + "worker/command/result";
		LOGGER.debug("Calling the POST REST service on '{}'. The request is '{}'.", url, requestEntity);
		ResponseEntity<String> response = restTemplate.exchange(url, 
				              									HttpMethod.POST,
				              									requestEntity,
				              									String.class);
		if (response.getStatusCode().is2xxSuccessful()) {
			LOGGER.debug("REST is called.");
		} else {
			LOGGER.error("REST is called but not getting back with 2XX status! response: {}", response);
		}
	}


	public void reportEvent(String message, LogLevelEnum logLevel, Long systmId, String uuid) {
		// building the request
		Map<String, Object> eventMap = new HashMap<>();
		eventMap.put("message", message);
		eventMap.put("systmId", systmId);
		eventMap.put("logLevel", logLevel.toString());
		eventMap.put("uuid", uuid);
		HttpEntity<?> requestEntity = buildRequestEntity(eventMap);
		
		// calling the REST
		String url = engineEndpoint + "/" + "worker/event";
		LOGGER.debug("Calling the POST REST service on '{}'. The request is '{}'.", url, requestEntity);
		ResponseEntity<String> response = restTemplate.exchange(url, 
				              									HttpMethod.POST,
				              									requestEntity,
				              									String.class);
		if (response.getStatusCode().is2xxSuccessful()) {
			LOGGER.debug("REST is called.");
		} else {
			LOGGER.error("REST is called but not getting back with 2XX status! response: {}", response);
		}
	}

	
	private HttpEntity<?> buildRequestEntity(Object objectToBeSent) {
		// setting the accepted HTTP type
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		httpHeaders.setContentType(MediaType.APPLICATION_JSON);
		// creating the HttpEntity to be sent
		HttpEntity<Object> requestEntity = new HttpEntity<Object>(objectToBeSent == null ? "parameters" : objectToBeSent, httpHeaders);
		// calling the engine
		return requestEntity;
	}


	public void setRestTemplate(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}
	
}
