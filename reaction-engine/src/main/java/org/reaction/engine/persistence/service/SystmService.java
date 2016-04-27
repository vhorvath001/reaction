package org.reaction.engine.persistence.service;

import java.util.List;

import org.reaction.common.domain.Systm;

public interface SystmService {

	public List<Systm> getSystmByHost(String host);
	
}
