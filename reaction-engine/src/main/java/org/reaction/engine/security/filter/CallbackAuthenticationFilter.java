package org.reaction.engine.security.filter;

import java.io.IOException;

import javax.mail.Part;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;


// it calls back to the reaction web app to check if token is valid
public class CallbackAuthenticationFilter extends OncePerRequestFilter {

	private static final String REACTION_TOKEN = "ReactionToken";
	
	restTemplate
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		String reactionToken = request.getHeader(REACTION_TOKEN);
		
		// checking if the token is in the request header
        if (reactionToken == null) {
            logger.warn("The Reaction token is missing");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
		
		// checking if the token contains the username and token
        String[] parts = reactionToken.split(":", 2);
        if (parts.length != 2 || parts[1] == null || parts[1].length() == 0) {
            logger.warn("The Reaction token invalid");
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CallbackAuthenticationFilter.badSignature: Invalid token");
            return;
        } else {
        	String username = parts[0];
        	String token = parts[1];
        	
        	// calling back the reaction web GUI to check the token
        	
        	
        	filterChain.doFilter(request, response);
        }
	}

}
