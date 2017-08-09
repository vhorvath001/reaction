package org.reaction.engine.security.filter;

import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.security.InvalidKeyException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;

import org.apache.commons.io.IOUtils;
import org.apache.commons.io.output.StringBuilderWriter;
import org.reaction.common.contants.Constants;
import org.reaction.common.contants.EncryptionTypeEnum;
import org.reaction.common.security.CryptoTool;
import org.reaction.common.writer.TeeWriter;
import org.reaction.engine.security.CachingRequestWrapper;
import org.reaction.engine.security.RequestWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.support.WebApplicationContextUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.core.type.TypeReference;

public class EncryptionFilter extends OncePerRequestFilter {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(EncryptionFilter.class);

	private CryptoTool cryptoTool;
	

	@Override
	protected void initFilterBean() throws ServletException {
		cryptoTool = WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext()).getBean(CryptoTool.class);
	}
	
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		LOGGER.debug("EncryptionFilter is in action.");
		
		// get the content of the request
		RequestWrapper requestWrapper = new RequestWrapper((HttpServletRequest) request);
		final byte[] contentAsByteArray = IOUtils.toByteArray(requestWrapper.getReader(), "UTF-8");
		LOGGER.trace("contentAsByteArray: " + new String(contentAsByteArray, "UTF-8"));
        
        // check if the request is encrypted (examine the HTTP header)
        EncryptionTypeEnum encryptionType = request.getHeader(Constants.HTTP_HEADER_SECURITY_SETTING) == null ? EncryptionTypeEnum.NONE :
        	EncryptionTypeEnum.findByCode(Integer.valueOf(request.getHeader(Constants.HTTP_HEADER_SECURITY_SETTING)));
        
        if (!encryptionType.equals(EncryptionTypeEnum.NONE)) {
	        // decrypt it and pass it to the other filters
        	String jsonStringEncrypted = new String(contentAsByteArray, "UTF-8");
        	final byte[] decryptedContentAsBytes;
        	try {
				decryptedContentAsBytes = cryptoTool.decrypt(jsonStringEncrypted, encryptionType);
				LOGGER.trace("decryptedContentAsBytes: " + new String(decryptedContentAsBytes, "UTF-8"));
			} catch (UnrecoverableKeyException | InvalidKeyException | KeyStoreException | NoSuchAlgorithmException | NoSuchPaddingException | IllegalBlockSizeException | BadPaddingException e) {
				throw new RuntimeException("Error occurred while decrypting!", e);
			}
        	requestWrapper.resetInputStream(decryptedContentAsBytes);
        }
		
        // executing the filter chain
        StringBuilderWriter branchedWriter = new StringBuilderWriter();
        filterChain.doFilter(requestWrapper, wrapResponseForLogging(response, branchedWriter));
		LOGGER.trace("response: " + branchedWriter.toString());
		
		if (!encryptionType.equals(EncryptionTypeEnum.NONE)) {
			// encypt the response body
			try {
				String encryptedResponse = new String(cryptoTool.encrypt(branchedWriter.toString().getBytes("UTF-8")), "UTF-8");
				LOGGER.trace("encrypted response: " + encryptedResponse);
				response.getWriter().write(encryptedResponse );
			} catch (UnrecoverableKeyException | InvalidKeyException | IllegalBlockSizeException | BadPaddingException | KeyStoreException | NoSuchAlgorithmException | NoSuchPaddingException e) {
				throw new RuntimeException("Error occurred while encrypting!", e);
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


	public void setCryptoTool(CryptoTool cryptoTool) {
		this.cryptoTool = cryptoTool;
	}

}