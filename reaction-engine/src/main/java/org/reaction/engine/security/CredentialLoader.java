package org.reaction.engine.security;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;

import org.reaction.common.exception.ReactionRuntimeException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.ResourceUtils;

public class CredentialLoader {

	
	private Map<String, String> credentails = new ConcurrentHashMap<>();
	@Value("${reaction.security.credentials_file}")
	private String credentialFilePath;
	
	 
	// In the file the credentials have to be specified in the following format
	//localhost=fjf9wiofjksdfu9iwerkj
	//ormlprap60    =jf8489jsdlk39fgnjfdpo3iflékelknsd
	//    the public key (username) and the private key (password) will be trimmed so it mustn't contain space!!
	@PostConstruct
	public void loadCredentail() {
		try(BufferedReader reader = new BufferedReader( new FileReader( ResourceUtils.getFile(credentialFilePath) )) ) {
			String line = null;
			while ((line = reader.readLine()) != null) {
				String[] credentials = line.split("=",2);
				if (credentials.length != 2 || credentials[0].length() == 0 || credentials[1].length() == 0) {
					throw new ReactionRuntimeException("The credential file doesn't contain credentials in the expected format!");
				}
				credentails.put(credentials[0].trim(), credentials[1].trim());
			}
        } catch (IOException e) {
        	throw new ReactionRuntimeException("Exception occured when trying to load the credential file!", e);
        }
	}


	public String getPrivateKey(String publicKey) {
		String privateKey = credentails.get(publicKey);
		if (privateKey == null) {
			throw new ReactionRuntimeException("No private key exists for the public key '" + publicKey + "'!");
		}
		return privateKey;
	}
	
}
