package org.reaction.engine.security.filter;


import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.util.Map;
import java.util.Objects;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;

import org.apache.commons.io.IOUtils;
import org.reaction.common.contants.Constants;
import org.reaction.common.contants.EncryptionTypeEnum;
import org.reaction.common.exception.ReactionRuntimeSecurityException;
import org.reaction.common.security.CryptoTool;
import org.reaction.common.security.HmacSignatureBuilder;
import org.reaction.engine.security.AuthHeader;
import org.reaction.engine.security.HmacUtil;
import org.reaction.engine.security.RequestWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Required;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

public class SecurityFilter extends OncePerRequestFilter {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(SecurityFilter.class);
	
    private UserDetailsService userDetailsService;
    private CryptoTool cryptoTool;

    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
    	LOGGER.debug("SecurityFilter is in action.");
    	
    	// **********************************************************************
    	// ***************************** decrypting *****************************
    	// **********************************************************************
		// get the content of the request
		RequestWrapper requestWrapper = new RequestWrapper((HttpServletRequest) request);
		final byte[] contentAsByteArray = IOUtils.toByteArray(requestWrapper.getReader(), "UTF-8");
		LOGGER.trace("contentAsByteArray: " + new String(contentAsByteArray, "UTF-8"));
        
        // check if the request is encrypted (examine the HTTP header)
		// if no SECURITY_SETTING is provided then the request is a suspicious one so use the strictest encryption
        EncryptionTypeEnum encryptionType = request.getHeader(Constants.HTTP_HEADER_SECURITY_SETTING) == null ? EncryptionTypeEnum.CERTIFICATE_BASED :
        	EncryptionTypeEnum.findByCode(Integer.valueOf(request.getHeader(Constants.HTTP_HEADER_SECURITY_SETTING)));
        
        byte[] decryptedContentAsBytes = contentAsByteArray;
        if (!encryptionType.equals(EncryptionTypeEnum.NONE)) {
	        // decrypt it and pass it to the other filters
        	try {
        		String encryptedSecurityKey = request.getHeader(Constants.HTTP_HEADER_SECURITY_KEY);
        		String parameterIV = request.getHeader(Constants.HTTP_HEADER_SECURITY_IV);
				decryptedContentAsBytes = cryptoTool.decrypt(new String(contentAsByteArray, "UTF-8"), 
						                                     encryptionType, 
						                                     encryptedSecurityKey == null ? null : encryptedSecurityKey.getBytes("UTF-8"),
						                                     parameterIV == null ? null : parameterIV.getBytes("UTF-8"));
				LOGGER.trace("decryptedContentAsBytes: " + new String(decryptedContentAsBytes, "UTF-8"));
			} catch (UnrecoverableKeyException | InvalidKeyException | KeyStoreException | NoSuchAlgorithmException | NoSuchPaddingException | IllegalBlockSizeException | BadPaddingException | InvalidAlgorithmParameterException e) {
				throw new RuntimeException("Error occurred while decrypting!", e);
			}
        }
        // it has to be reset as the position of the ByteArrayInputStream is at the end -> the reset will get to the beginning so the subsequent filters / service can read the content
        requestWrapper.resetInputStream(decryptedContentAsBytes);	
    	
    	
    	// **********************************************************************
    	// *************************** HMAC authentication **********************
    	// **********************************************************************
        final AuthHeader authHeader = HmacUtil.getAuthHeader(request);

        if (authHeader == null) {
            // invalid authorization token
        	LOGGER.warn("Authorization header is missing");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // getting the username (api key) from the credentials file and load the userDetails object
        final String username = authHeader.getApiKey();
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        Objects.requireNonNull(userDetails);

        // create the signatureBuilder
        final HmacSignatureBuilder signatureBuilder = new HmacSignatureBuilder()
                .method(request.getMethod())
        		.endpoint(request.getRequestURL().toString())
                .contentType(request.getContentType() == null ? MediaType.APPLICATION_JSON_VALUE : request.getContentType())
                .date(request.getHeader(HttpHeaders.DATE))
                .nonce(authHeader.getNonce())
                .apiKey(username)
                .apiSecret(userDetails.getPassword())
                .payload(decryptedContentAsBytes);
        
        // comparing the hash values
        if (!signatureBuilder.isHashEquals(authHeader.getDigest())) {
        	LOGGER.error("HmacAccessFilter.badSignature: The hash values are not matching! The REST client cannot be authenticated.");
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "HmacAccessFilter.badSignature: Invalid authorization data");            
        } 
        else {
	        final PreAuthenticatedAuthenticationToken authentication = new PreAuthenticatedAuthenticationToken(userDetails.getUsername(), null, userDetails.getAuthorities());
	        authentication.setDetails(userDetails);
	        
	    	// **********************************************************************
	    	// ***************************** filterChain.doFilter *******************
	    	// **********************************************************************	        
	        SecurityContextHolder.getContext().setAuthentication(authentication);
	        try {
	        	ResponseWrapper responseWrapper = new ResponseWrapper((HttpServletResponse) response);
	            filterChain.doFilter(requestWrapper, responseWrapper);
	            byte[] dataResponse = responseWrapper.getDataStream();
	    		LOGGER.trace("response: " + new String(dataResponse, "UTF-8"));

	        	// **********************************************************************
	        	// ***************************** encrypting *****************************
	        	// **********************************************************************	        
	    		if (encryptionType.equals(EncryptionTypeEnum.CERTIFICATE_BASED)) {
	    			try {
		    			// encrypt the response body
	    				Map<String, byte[]> encrypted = cryptoTool.encrypt(dataResponse, encryptionType);
	    				response.addHeader(Constants.HTTP_HEADER_SECURITY_IV, new String(encrypted.get("IV"), "UTF-8"));
	    				byte[] encryptedDataResponse = encrypted.get("data");
	    				LOGGER.trace("encrypted response: " + new String(encryptedDataResponse, "UTF-8"));
	    				byte[] encryptedKey = encrypted.get("key");
	    				response.addHeader(Constants.HTTP_HEADER_SECURITY_KEY, new String(encryptedKey, "UTF-8"));
	    				response.setContentLength(encryptedDataResponse.length);
	    				// and send it
	    				response.getOutputStream().write(encryptedDataResponse);
	    			} catch (UnrecoverableKeyException | InvalidKeyException | IllegalBlockSizeException | BadPaddingException | KeyStoreException | NoSuchAlgorithmException | NoSuchPaddingException e) {
	    				throw new ReactionRuntimeSecurityException("Error occurred while encrypting!", e);
	    			}
	    		} else if (encryptionType.equals(EncryptionTypeEnum.CREDENTIAL_BASED)) {
	    			throw new ReactionRuntimeSecurityException("Not implemented yet...");
	    		}
	        } finally {
	            SecurityContextHolder.clearContext();
	        }
        }
    }

    
    @Required
	public void setCryptoTool(CryptoTool cryptoTool) {
		this.cryptoTool = cryptoTool;
	}

	
    @Required
    public void setUserDetailsService(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

}

class ResponseWrapper extends HttpServletResponseWrapper {

	ByteArrayOutputStream output;
	FilterServletOutputStream filterOutput;

	public ResponseWrapper(HttpServletResponse response) {
		super(response);
		output = new ByteArrayOutputStream();
	}

	@Override
	public ServletOutputStream getOutputStream() throws IOException {
		if (filterOutput == null) {
			filterOutput = new FilterServletOutputStream(output);
		}
		return filterOutput;
	}

	public byte[] getDataStream() {
		return output.toByteArray();
	}
}


class FilterServletOutputStream extends ServletOutputStream {

	DataOutputStream output;

	public FilterServletOutputStream(OutputStream output) {
		this.output = new DataOutputStream(output);
	}

	@Override
	public void write(int arg0) throws IOException {
		output.write(arg0);
	}

	@Override
	public void write(byte[] arg0, int arg1, int arg2) throws IOException {
		output.write(arg0, arg1, arg2);
	}

	@Override
	public void write(byte[] arg0) throws IOException {
		output.write(arg0);
	}

	@Override
	public boolean isReady() {
		return false;
	}

	@Override
	public void setWriteListener(WriteListener listener) {
	}
}