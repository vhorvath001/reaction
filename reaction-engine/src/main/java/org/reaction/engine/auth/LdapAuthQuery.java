package org.reaction.engine.auth;

import java.util.List;

public class LdapAuthQuery implements AuthQuery {

	@Override
	public List<String> getEmailsByPermissionsAndAccesGroups(List<String> permissions, List<String> accessGroups) {
		throw new RuntimeException("Not implemented yet!");
	}

	@Override
	public List<String> getEmailsByAccesGroups(List<String> accessGroups) {
		throw new RuntimeException("Not implemented yet!");
	}

}
