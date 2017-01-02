package org.reaction.worker.call;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.domain.Systm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

public class RestClient {

	
	@Value("${network.localhost_name}")
	private String host;
	
	@Value("${rest_call.engine_endpoint}")
	private String engineEndpoint;

	private RestTemplate restTemplate;
	
	
	public List<Map<String, String>> getCommands() {
		ResponseEntity<List> responseEntity = callEngine("/command/" + host, null, HttpMethod.GET, List.class);
		return responseEntity.getBody();
	}

	
	public List<Systm> getSystms() {
		ResponseEntity<List> responseEntity = callEngine("/systm/" + host, null, HttpMethod.GET, List.class);
		return responseEntity.getBody();
	}


	public void sendResult(String eventLifeId, boolean successful, String result) {
		Map<String, Object> commandResult = new HashMap<>();
		commandResult.put("eventLifeId", eventLifeId);
		commandResult.put("result", result);
		commandResult.put("successful", successful);
		
		callEngine("/command/result", commandResult, HttpMethod.POST, String.class);
	}


	public void reportEvent(String message, LogLevelEnum logLevel, Long systmId) {
		Map<String, Object> eventMap = new HashMap<>();
		eventMap.put("message", message);
		eventMap.put("systmId", systmId);
		eventMap.put("logLevel", logLevel.toString());
		
		callEngine("/command/result", eventMap, HttpMethod.POST, String.class);
	}

	
	private <T> ResponseEntity<T> callEngine(String url, Object objectToBeSent, HttpMethod httpMethod, Class<T> clazz) {
		// setting the accepted HTTP type
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		// creating the HttpEntity to be sent
		HttpEntity<Object> requestEntity = new HttpEntity<Object>(objectToBeSent == null ? "parameters" : objectToBeSent, httpHeaders);
		// calling the engine
		return restTemplate.exchange(engineEndpoint + "/" + url, httpMethod, requestEntity, clazz);
	}


	public void setRestTemplate(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}
	
}
