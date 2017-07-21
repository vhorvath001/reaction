package org.reaction.engine.security.filter;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.mail.Part;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.reaction.common.dto.SystmWithErrorDetectorPattern;
import org.reaction.engine.boot.ReactionBoot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UriTemplate;


// it calls back to the reaction web app to check if token is valid
public class CallbackAuthenticationFilter extends OncePerRequestFilter {

	private static final String REACTION_TOKEN = "ReactionToken";
	private static final String REACTION_TOKEN_URL = "ReactionTokenUrl";
	private static final Logger LOGGER = LoggerFactory.getLogger(CallbackAuthenticationFilter.class);
	
	@Autowired
	private RestTemplate restTemplate;
	@Autowired
	private ReactionBoot reactionBoot;
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		String reactionToken = request.getHeader(REACTION_TOKEN);
		String reactionTokenUrl = request.getHeader(REACTION_TOKEN_URL);
		
		// checking if the token is in the request header
        if (reactionToken == null) {
        	LOGGER.warn("The Reaction token is missing");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "CallbackAuthenticationFilter.badSignature: the Reaction token is missing");
            return;
        }
		
		// checking if the token URL is in the request header
        if (reactionTokenUrl == null) {
        	LOGGER.warn("The Reaction token URL is missing");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "CallbackAuthenticationFilter.badSignature: the Reaction token URL is missing");
            return;
        }

        // checking if the token contains the username and token
        String[] parts = reactionToken.split(":", 2);
        if (parts.length != 2 || parts[1] == null || parts[1].length() == 0) {
        	LOGGER.warn("The Reaction token is invalid");
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CallbackAuthenticationFilter.badSignature: Invalid token");
            return;
        } else {
        	String username = parts[0];
        	String uid = parts[1];
        	
        	// calling back the reaction web GUI to check the token
        	String error = isValid(username, uid, reactionTokenUrl);
        	if (error == null) {
        		filterChain.doFilter(request, response);
        	} else {
        		LOGGER.warn("The Reaction token is invalid in Reaction web admin! " + error);
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "CallbackAuthenticationFilter.badSignature: " + error);
                return;
        	}
        }
	}

	
	private String isValid(String username, String uid, String reactionTokenUrl) throws UnsupportedEncodingException {
		// producing the url
		String url = reactionBoot.getWebGuiUrl() + "/authentication/check";
		LOGGER.info("Will call (POST) the web GUI on '" + url + "' to check if the token is valid. username={}, uid={}, reactionTokenUrl={}", username, uid, reactionTokenUrl);
		
		// creating the request
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		httpHeaders.setContentType(MediaType.APPLICATION_JSON);
		// creating the HttpEntity to be sent
		Map<String, Object> body = new HashMap<>();
		body.put("ReactionToken", username + ":" + uid);
		body.put("ReactionTokenUrl", reactionTokenUrl);
		HttpEntity<Object> requestEntity = new HttpEntity<Object>(body, httpHeaders);
		
		// calling & verifying it
		try {
			ResponseEntity<String> responseEntity = restTemplate.exchange(url, 
	                                                                       HttpMethod.POST,
	                                                                       requestEntity,
	                                                                       new ParameterizedTypeReference<String>() {});
			LOGGER.debug("The response status is {}, the body is {}.", responseEntity.getStatusCodeValue(), responseEntity.getBody());
			if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody().contains("true")) {
				return null;
			} else {
				return responseEntity.getStatusCode().value() + " (" + responseEntity.getStatusCode() + ") : " + responseEntity.getBody();
			}
		} catch(HttpClientErrorException|HttpServerErrorException e) {
			LOGGER.warn("HTTP 4xx error received!", e);
			return e.getMessage() + " - " + e.getResponseBodyAsString();
		} catch(Exception e) {
			LOGGER.warn("Error occured while calling the REST service!", e);
			return "Reaction web GUI cannot be called! Reason:" + e.getMessage();
		}
	}

}
