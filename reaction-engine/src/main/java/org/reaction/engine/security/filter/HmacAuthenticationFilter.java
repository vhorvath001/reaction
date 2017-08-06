package org.reaction.engine.security.filter;


import java.io.IOException;
import java.util.Objects;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtils;
import org.reaction.common.security.HmacSignatureBuilder;
import org.reaction.engine.security.AuthHeader;
import org.reaction.engine.security.HmacUtil;
import org.reaction.engine.security.RequestWrapper;
import org.springframework.beans.factory.annotation.Required;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

public class HmacAuthenticationFilter extends OncePerRequestFilter {

	
    private UserDetailsService userDetailsService;

    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
    	logger.debug("HmacAuthenticationFilter is in action.");
        final AuthHeader authHeader = HmacUtil.getAuthHeader(request);

        if (authHeader == null) {
            // invalid authorization token
            logger.warn("Authorization header is missing");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        final String username = authHeader.getApiKey();

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        Objects.requireNonNull(userDetails);

//        CachingRequestWrapper requestWrapper = new CachingRequestWrapper(request);
//        final byte[] contentAsByteArray = requestWrapper.getContentAsByteArray();
		RequestWrapper wrappedRequest = new RequestWrapper((HttpServletRequest) request);
		final byte[] contentAsByteArray = IOUtils.toByteArray(wrappedRequest.getReader());

        final HmacSignatureBuilder signatureBuilder = new HmacSignatureBuilder()
                .method(request.getMethod())
        		.endpoint(request.getRequestURL().toString())
                .contentType(request.getContentType() == null ? MediaType.APPLICATION_JSON_VALUE : request.getContentType())
                .date(request.getHeader(HttpHeaders.DATE))
                .nonce(authHeader.getNonce())
                .apiKey(username)
                .apiSecret(userDetails.getPassword())
                .payload(contentAsByteArray);
        
        if (!signatureBuilder.isHashEquals(authHeader.getDigest())) {
            logger.error("HmacAccessFilter.badSignature: The hash values are not matching! The REST client cannot be authenticated.");
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "HmacAccessFilter.badSignature: Invalid authorization data");            
        } 
        else {
	        final PreAuthenticatedAuthenticationToken authentication = new PreAuthenticatedAuthenticationToken(
	                userDetails.getUsername(),
	                null,
	                userDetails.getAuthorities());
	        authentication.setDetails(userDetails);
	
	        SecurityContextHolder.getContext().setAuthentication(authentication);
	        try {
	            filterChain.doFilter(wrappedRequest, response);
	        } finally {
	            SecurityContextHolder.clearContext();
	        }
        }
    }

    @Required
    public void setUserDetailsService(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

}