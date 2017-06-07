package org.reaction.engine.auth;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

public class DjangoAuthQuery implements AuthQuery {

	
	@Autowired
	private NamedParameterJdbcTemplate jdbcTemplate;
	
	@Override
	public List<String> getEmailsByPermissionsAndAccesGroups(List<String> permissions, List<String> accessGroups) {
		String sql = "SELECT u.email, pr.access_groups " +
	                 "FROM reactionstore.auth_permission p, reactionstore.auth_user u LEFT OUTER JOIN reactionstore.profile pr ON pr.user_id = u.id, reactionstore.auth_user_user_permissions up " +
	                 "WHERE p.id = up.permission_id AND up.user_id = u.id AND u.email IS NOT NULL AND LENGTH(TRIM(u.email)) > 0 AND p.codename IN (:permissions) ";
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("permissions", permissions);		
		List<Map<String,Object>> result = jdbcTemplate.queryForList(sql, parameters);
		
		if (accessGroups == null) {
			return result.stream()
					     .map(r -> r.get("email").toString())
					     .collect(Collectors.toList());
		} else {
			return result.stream()
					     .filter(r -> {
					    	 if (r.get("access_groups") == null) {
					    		 return false;
					    	 } else {
					    		 List<String> common = Arrays.stream(  r.get("access_groups").toString().split(",")  ).map(ag -> ag.trim())
					    				                                                                              .filter(accessGroups::contains)
					    				                                                                              .collect(Collectors.toList());
					    		 return common.size() > 0;
					    	 }
					     })
					     .map(r -> r.get("email").toString())
					     .collect(Collectors.toList());
		}
	}
	
}