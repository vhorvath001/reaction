package org.reaction.worker.call;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.dto.SystmWithErrorDetectorPattern;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.common.security.HmacSignatureBuilder;
import org.reaction.worker.utils.CredentialLoader;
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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class RestClient {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(RestClient.class);
	private static final String USER_AGENT = "Reaction Rest client";
	
			
	@Value("${network.localhost_name}")
	private String host;
	
	@Value("${rest_call.engine_endpoint}")
	private String engineEndpoint;

	private RestTemplate restTemplate;
	private CredentialLoader credentialLoader;
	private ObjectMapper objectMapper = new ObjectMapper();
	
	
	public List<Map<String, String>> getCommands() {
		try {
			String resource = "worker/command/" + host;
			String url = engineEndpoint + "/" + resource;

			// building the request
			HttpEntity<?> requestEntity = buildRequestEntity(null, HttpMethod.POST, url);
			
			// calling the REST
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
			String resource = "worker/system/" + host;
			String url = engineEndpoint + "/" + resource;

			// building the request
			HttpEntity<?> requestEntity = buildRequestEntity(null, HttpMethod.GET, url);
			
			// calling the REST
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
		String resource = "worker/command/result";
		String url = engineEndpoint + "/" + resource;

		// building the request
		Map<String, Object> commandResult = new HashMap<>();
		commandResult.put("eventLifeId", eventLifeId);
		commandResult.put("output", output);
		commandResult.put("extractedValue", extractedValue);
		commandResult.put("successful", successful);
		HttpEntity<?> requestEntity = buildRequestEntity(commandResult, HttpMethod.POST, url);
		
		// calling the REST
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
		String resource = "worker/event";
		String url = engineEndpoint + "/" + resource;

		// building the request
		Map<String, Object> eventMap = new HashMap<>();
		eventMap.put("message", message);
		eventMap.put("systmId", systmId);
		eventMap.put("logLevel", logLevel.toString());
		eventMap.put("uuid", uuid);
		HttpEntity<?> requestEntity = buildRequestEntity(eventMap, HttpMethod.POST, url);
		
		// calling the REST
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

	
	private HttpEntity<?> buildRequestEntity(Object objectToBeSent, HttpMethod httpMethod, String url) {
		// setting the accepted HTTP type
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		httpHeaders.setContentType(MediaType.APPLICATION_JSON);
		// adding the HMAC token to the header
		addHmacTokenToHeader(httpHeaders, httpMethod, objectToBeSent, url);
		// creating the HttpEntity to be sent
		HttpEntity<Object> requestEntity = new HttpEntity<Object>(objectToBeSent == null ? "parameters" : objectToBeSent, httpHeaders);
		return requestEntity;
	}


	private void addHmacTokenToHeader(HttpHeaders httpHeaders, HttpMethod httpMethod, Object objectToBeSent, String url) {
        String apiKey = credentialLoader.getPublicKey();
        String apiSecret = credentialLoader.getPrivateKey();

        String nonce = UUID.randomUUID().toString();

        httpHeaders.setDate(Clock.systemUTC().millis());
        String dateString = httpHeaders.getFirst(HttpHeaders.DATE);

        String valueAsString = "";
        if (objectToBeSent != null) {
	        try {
	            valueAsString = objectMapper.writeValueAsString(objectToBeSent);
	        } catch (JsonProcessingException e) {
	            throw new RuntimeException(e);
	        }
        }
        System.out.println("..................valueAsString="+valueAsString);

        final HmacSignatureBuilder signatureBuilder = new HmacSignatureBuilder()
                .method(httpMethod.name())
                .endpoint(url)
                .apiKey(apiKey)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .nonce(nonce)
                .date(dateString)
                .apiSecret(apiSecret)
                .payload(valueAsString.getBytes(StandardCharsets.UTF_8));
        final String signature = signatureBuilder.buildAsBase64String();

        final String authHeader = signatureBuilder.getAlgorithm() + " " + apiKey + ":" + nonce + ":" + signature;
        httpHeaders.add(HttpHeaders.AUTHORIZATION, authHeader);

        httpHeaders.add(HttpHeaders.USER_AGENT, USER_AGENT);
	}


	public void setRestTemplate(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	public void setCredentialLoader(CredentialLoader credentialLoader) {
		this.credentialLoader = credentialLoader;
	}
	
}
