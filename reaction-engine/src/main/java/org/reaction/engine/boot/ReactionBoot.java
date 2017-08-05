package org.reaction.engine.boot;

import javax.annotation.PostConstruct;

import org.reaction.common.contants.Constants;
import org.reaction.common.exception.ReactionRuntimeException;

public class ReactionBoot {

	private String configFile;
	
	@PostConstruct
	public void boot() {
		configFile = get(Constants.SYSPROP_ENGINE_CONFIG_FILE);
	}
	
	
	private String get(String prop) {
		String propValue = System.getProperty(prop);
		if (propValue == null) {
			throw new ReactionRuntimeException("The '" + prop + "' system property is not defined!");
		}
		return propValue;
	}


	public String getConfigFile() {
		return configFile;
	}
	
}
