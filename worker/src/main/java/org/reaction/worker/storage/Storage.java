package org.reaction.worker.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.reaction.common.domain.Systm;
import org.reaction.worker.log.LogReader;

public class Storage {

	
	private volatile Map<Long, Systm> observedSystems = new ConcurrentHashMap<>();
	private volatile Map<Long, LogReader> logReaders = new ConcurrentHashMap<>();
	
	
	public Systm getObservedSystem(Systm systm) {
		return observedSystems.get(systm.getId());
	}

	public synchronized void removeFromObservedSystems(Systm systm) {
		observedSystems.remove(systm.getId());
	}

	public synchronized void addToObservedSystems(Systm systm) {
		observedSystems.put(systm.getId(), systm);
	}
	
	
	public synchronized void addToLogReaders(Systm systm, LogReader logReader) {
		logReaders.put(systm.getId(), logReader);
	}
	
	public synchronized void stopLogReader(Systm systm) {
		logReaders.get(systm.getId()).stop();
		logReaders.remove(systm.getId());
	}

	
	public Map<Long, Systm> getObservedSystems() {
		return observedSystems;
	}

	public void setObservedSystems(Map<Long, Systm> observedSystems) {
		this.observedSystems = observedSystems;
	}

	public Map<Long, LogReader> getLogReaders() {
		return logReaders;
	}

	public void setLogReaders(Map<Long, LogReader> logReaders) {
		this.logReaders = logReaders;
	}

}