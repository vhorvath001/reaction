package org.reaction.worker.thread;

public class ThreadManager {

	
	public void startNewThread(Runnable runnable) {
		new Thread(runnable).start();
	}
}
