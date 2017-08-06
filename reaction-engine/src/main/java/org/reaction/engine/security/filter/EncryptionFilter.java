package org.reaction.engine.security.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtils;
import org.reaction.common.contants.Constants;
import org.reaction.common.contants.EncryptionTypeEnum;
import org.reaction.common.security.CryptoTool;
import org.reaction.engine.security.RequestWrapper;
import org.springframework.web.filter.OncePerRequestFilter;

public class EncryptionFilter extends OncePerRequestFilter {

	
	private CryptoTool cryptoTool;
	
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		logger.debug("EncryptionFilter is in action.");
		
		// get the content of the request
//		CachingRequestWrapper requestWrapper = new CachingRequestWrapper(request);
//        final byte[] contentAsByteArray = requestWrapper.getContentAsByteArray();
		RequestWrapper wrappedRequest = new RequestWrapper((HttpServletRequest) request);
		final byte[] contentAsByteArray = IOUtils.toByteArray(wrappedRequest.getReader());
        
        // check if the request is encrypted (examine the HTTP header)
        EncryptionTypeEnum encryptionType = request.getHeader(Constants.HTTP_HEADER_SECURITY_SETTING) == null ? EncryptionTypeEnum.NONE :
        	EncryptionTypeEnum.findByCode(Integer.valueOf(request.getHeader(Constants.HTTP_HEADER_SECURITY_SETTING)));
        
        if (!encryptionType.equals(EncryptionTypeEnum.NONE)) {
	        // decrypt it and pass it to the other filters
        	String jsonStringEncrypted = new String(contentAsByteArray, "UTF-8");
//        	Object content = cryptoTool.decrypt(jsonStringEncrypted, encryptionType, new TypeReference<Object>() {});
//        	wrappedRequest.resetInputStream();
        }
		
        // executing the filter chain
		filterChain.doFilter(wrappedRequest, response);
		
		if (!encryptionType.equals(EncryptionTypeEnum.NONE)) {
			// encypt the response body
			//???
		}
	}


	public void setCryptoTool(CryptoTool cryptoTool) {
		this.cryptoTool = cryptoTool;
	}

}
