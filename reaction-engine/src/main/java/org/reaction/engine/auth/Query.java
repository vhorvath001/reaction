package org.reaction.engine.auth;

import java.util.List;

public interface Query {

	List<String> getEmailsByPermissionsAndAccesGroups(List<String> permissions, List<String> accessGroups);
}
