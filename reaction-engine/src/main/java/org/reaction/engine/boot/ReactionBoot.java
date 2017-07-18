package org.reaction.engine.boot;

import javax.annotation.PostConstruct;

import org.reaction.common.contants.Constants;
import org.reaction.common.exception.ReactionRuntimeException;

public class ReactionBoot {

	private String credentialFilePath;
	private String webGuiUrl;
	
	@PostConstruct
	public void boot() {
		credentialFilePath = get(Constants.SYSPROP_CREDENTIAL_FILE_PATH_IN_ENGINE);
		webGuiUrl = get(Constants.SYSPROP_WEBGUI_URL);
	}
	
	
	private String get(String prop) {
		String propValue = System.getProperty(prop);
		if (propValue == null) {
			throw new ReactionRuntimeException("The '" + prop + "' system property is not defined!");
		}
		return propValue;
	}


	public String getCredentialFilePath() {
		return credentialFilePath;
	}


	public String getWebGuiUrl() {
		return webGuiUrl;
	}
	
}
