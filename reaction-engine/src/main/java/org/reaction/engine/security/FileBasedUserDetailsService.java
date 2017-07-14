package org.reaction.engine.security;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Required;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class FileBasedUserDetailsService implements UserDetailsService {

	
    private CredentialLoader credentialLoader;

    
	@Override
	public UserDetails loadUserByUsername(String publicKey) throws UsernameNotFoundException {
		String privateKey = credentialLoader.getPrivateKey(publicKey);
		if (privateKey == null) {
			throw new UsernameNotFoundException("The user '" + publicKey + "' is invalid!");
		}
		return new User(publicKey, privateKey, new ArrayList<>());
	}


    @Required
	public void setCredentialLoader(CredentialLoader credentialLoader) {
		this.credentialLoader = credentialLoader;
	}
	
}
