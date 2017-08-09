package org.reaction.engine.security.filter;


import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Writer;
import java.security.InvalidKeyException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.util.Objects;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;

import org.apache.commons.io.IOUtils;
import org.apache.commons.io.output.StringBuilderWriter;
import org.reaction.common.contants.Constants;
import org.reaction.common.contants.EncryptionTypeEnum;
import org.reaction.common.security.CryptoTool;
import org.reaction.common.security.HmacSignatureBuilder;
import org.reaction.common.writer.TeeWriter;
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
    	LOGGER.debug("HmacAuthenticationFilter is in action.");
    	
    	// **********************************************************************
    	// ***************************** decrypting *****************************
    	// **********************************************************************
		// get the content of the request
		RequestWrapper requestWrapper = new RequestWrapper((HttpServletRequest) request);
		final byte[] contentAsByteArray = IOUtils.toByteArray(requestWrapper.getReader(), "UTF-8");
		LOGGER.trace("contentAsByteArray: " + new String(contentAsByteArray, "UTF-8"));
        
        // check if the request is encrypted (examine the HTTP header)
        EncryptionTypeEnum encryptionType = request.getHeader(Constants.HTTP_HEADER_SECURITY_SETTING) == null ? EncryptionTypeEnum.NONE :
        	EncryptionTypeEnum.findByCode(Integer.valueOf(request.getHeader(Constants.HTTP_HEADER_SECURITY_SETTING)));
        
        byte[] decryptedContentAsBytes = contentAsByteArray;
        if (!encryptionType.equals(EncryptionTypeEnum.NONE)) {
	        // decrypt it and pass it to the other filters
        	String jsonStringEncrypted = new String(contentAsByteArray, "UTF-8");
        	try {
				decryptedContentAsBytes = cryptoTool.decrypt(jsonStringEncrypted, encryptionType);
				LOGGER.trace("decryptedContentAsBytes: " + new String(decryptedContentAsBytes, "UTF-8"));
			} catch (UnrecoverableKeyException | InvalidKeyException | KeyStoreException | NoSuchAlgorithmException | NoSuchPaddingException | IllegalBlockSizeException | BadPaddingException e) {
				throw new RuntimeException("Error occurred while decrypting!", e);
			}
        }
        // it has to be reset as the position of the ByteArrayInputStream is at the end -> the reset will get to the beginning so the subsequent filters / service can read the content
        requestWrapper.resetInputStream(contentAsByteArray);	
    	
    	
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
	            StringBuilderWriter branchedWriter = new StringBuilderWriter();
	            filterChain.doFilter(requestWrapper, wrapResponseForLogging(response, branchedWriter));
	    		LOGGER.trace("response: " + branchedWriter.toString());

	        	// **********************************************************************
	        	// ***************************** encrypting *****************************
	        	// **********************************************************************	        
	    		if (!encryptionType.equals(EncryptionTypeEnum.NONE)) {
	    			// encypt the response body
	    			try {
	    				String encryptedResponse = new String(cryptoTool.encrypt(branchedWriter.toString().getBytes("UTF-8")), "UTF-8");
	    				LOGGER.trace("encrypted response: " + encryptedResponse);
	    				response.getWriter().write("a" );
	    			} catch (UnrecoverableKeyException | InvalidKeyException | IllegalBlockSizeException | BadPaddingException | KeyStoreException | NoSuchAlgorithmException | NoSuchPaddingException e) {
	    				throw new RuntimeException("Error occurred while encrypting!", e);
	    			}			
	    		}
	        } finally {
	            SecurityContextHolder.clearContext();
	        }
        }
    }

    
	private HttpServletResponse wrapResponseForLogging(HttpServletResponse response, final Writer branchedWriter) {
	    return new HttpServletResponseWrapper(response) {
	        PrintWriter writer;

	        @Override
	        public synchronized PrintWriter getWriter() throws IOException {
	            if (writer == null) {
	                writer = new PrintWriter(new TeeWriter(super.getWriter(), branchedWriter));
	            }
	            return writer;
	        }
	    };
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


class HttpServletResponseCopier extends HttpServletResponseWrapper {

    private ServletOutputStream outputStream;
    private PrintWriter writer;
    private ServletOutputStreamCopier copier;

    public HttpServletResponseCopier(HttpServletResponse response) throws IOException {
        super(response);
    }

    @Override
    public ServletOutputStream getOutputStream() throws IOException {
        if (writer != null) {
            throw new IllegalStateException("getWriter() has already been called on this response.");
        }

        if (outputStream == null) {
            outputStream = getResponse().getOutputStream();
            copier = new ServletOutputStreamCopier(outputStream);
        }

        return copier;
    }

    @Override
    public PrintWriter getWriter() throws IOException {
        if (outputStream != null) {
            throw new IllegalStateException("getOutputStream() has already been called on this response.");
        }

        if (writer == null) {
            copier = new ServletOutputStreamCopier(getResponse().getOutputStream());
            writer = new PrintWriter(new OutputStreamWriter(copier, getResponse().getCharacterEncoding()), true);
        }

        return writer;
    }

    @Override
    public void flushBuffer() throws IOException {
        if (writer != null) {
            writer.flush();
        } else if (outputStream != null) {
            copier.flush();
        }
    }

    public byte[] getCopy() {
        if (copier != null) {
            return copier.getCopy();
        } else {
            return new byte[0];
        }
    }

}


class ServletOutputStreamCopier extends ServletOutputStream {

    private OutputStream outputStream;
    private ByteArrayOutputStream copy;

    public ServletOutputStreamCopier(OutputStream outputStream) {
        this.outputStream = outputStream;
        this.copy = new ByteArrayOutputStream(1024);
    }

    @Override
    public void write(int b) throws IOException {
        outputStream.write(b);
        copy.write(b);
    }

    public byte[] getCopy() {
        return copy.toByteArray();
    }

}