package org.reaction.engine.security;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;

import org.reaction.common.contants.Constants;
import org.reaction.common.exception.ReactionRuntimeException;
import org.springframework.beans.factory.annotation.Value;

public class CredentialLoader {

	
	private Map<String, String> credentails = new ConcurrentHashMap<>();
	
	 
	// In the file the credentials have to be specified in the following format
	//localhost=fjf9wiofjksdfu9iwerkj
	//ormlprap60    =jf8489jsdlk39fgnjfdpo3iflékelknsd
	//    the public key (username) and the provate key (password) will be trimmed so it mustn't contain space!!
	@PostConstruct
	public void loadCredentail() {
		String filePath = getFilePath();
		try(BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
			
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


	private String getFilePath() {
		String filePath = System.getProperty(Constants.SYSPROP_CREDENTIAL_FILE_PATH_IN_ENGINE);
		if (filePath == null) {
			throw new ReactionRuntimeException("The '" + Constants.SYSPROP_CREDENTIAL_FILE_PATH_IN_ENGINE + "' system proeprty is not defined!");
		}
		return filePath;
	}


	public String getPrivateKey(String publicKey) {
		return credentails.get(publicKey);
	}
	
}
