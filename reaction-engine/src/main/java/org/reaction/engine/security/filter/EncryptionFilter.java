package org.reaction.engine.security.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.reaction.engine.security.CachingRequestWrapper;
import org.springframework.web.filter.OncePerRequestFilter;

public class EncryptionFilter extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		logger.debug("EncryptionFilter is in action.");
		
		// get the content of the request
		CachingRequestWrapper requestWrapper = new CachingRequestWrapper(request);
        final byte[] contentAsByteArray = requestWrapper.getContentAsByteArray();
        
        // check if the request is encrypted (examine the HTTP header)
        ???
        
        // decrypt it and pass it to the other filters
        ???
		
        // executing the filter chain
		filterChain.doFilter(requestWrapper, response);
		
		// encypt the response body
		???
	}

}
