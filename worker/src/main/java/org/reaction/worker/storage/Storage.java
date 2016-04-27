package org.reaction.worker.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.reaction.common.domain.Systm;

public class Storage {

	
	private volatile Map<String, Systm> observedSystems = new ConcurrentHashMap<>();
//	private Map<String, Runnable> runningThreads = new ConcurrentHashMap<>();
	
	
	public Map<String, Systm> getObservedSystems() {
		return observedSystems;
	}

	
	public synchronized void removedFromObservedSystems(String system) {
		observedSystems.remove(system);
	}

	public synchronized void addToObservedSystems(Systm systm) {
		observedSystems.put(systm.getName(), systm);
	}
	
//	public Map<String, Runnable> getRunningThreads() {
//		return runningThreads;
//	}
	
}