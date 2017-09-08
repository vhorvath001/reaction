package org.reaction.loadtest;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoadTest {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(LoadTest.class);
	private static final Map<Integer, String> irrelevantMessages = new HashMap<>();
	
	static {
		irrelevantMessages.put(0, "org.acme.super.ExportExpection: There was a problem in Melius export!");
		irrelevantMessages.put(1, "java.lang.NullPointerException");
		irrelevantMessages.put(2, "Everything is alright!");
		irrelevantMessages.put(3, "Everything is doomed...");
	}
	
	
	public static void main(String[] args) throws InterruptedException {
		// the length of the load test (in sec)
		int testLength = 60;
//		// the number of the flows that will be initiated (it doesn't mean that they will be started...)
//		int startedAllFlows = 100;
//		// the number of the flows that will be started
//		//   startedAllFlows >= startedRealFlows  - it is because the timeperiod between executions can be set for the execution
//		//      flow so the same flow won't be started if it is in this period
//		int startedRealFlows = 60;
		String logMessage = "org.acme.super.ExportExpection: There was a problem in Ares export!";
		int periodBetweenExecutions = 5000; // 5 sec
		
		int nrOfStartedFlows = 1;
		
		long startingTime = Calendar.getInstance().getTimeInMillis();
		// the loop below will log the logmessage and "wait" (it means that it will write irrelevant log messages to the file) 
		//    for a random number millisec
		while (Calendar.getInstance().getTimeInMillis() < startingTime + testLength*1000) {
			LOGGER.error(logMessage);
			long waitingPeriod = ThreadLocalRandom.current().nextLong(10, 10000); // random number between 10 and 10000
			//
			long loopStartingTime = Calendar.getInstance().getTimeInMillis();
			while(Calendar.getInstance().getTimeInMillis() < loopStartingTime + waitingPeriod) {
				if (waitingPeriod % 2 == 0) {
					LOGGER.error(getIrrelevantMessage());
				} else {
					LOGGER.info(getIrrelevantMessage());
				}
//				Thread.sleep(ThreadLocalRandom.current().nextLong(10, 200));
				Thread.sleep(ThreadLocalRandom.current().nextLong(400, 2000));
			}
			// count how many flow will be started 
			if (Calendar.getInstance().getTimeInMillis() - loopStartingTime > periodBetweenExecutions) {
				nrOfStartedFlows++;
			}
		}
			
		System.out.println("The number of started flows: " + nrOfStartedFlows);
		
		
		
		
		
		
		
//		for (int i = 0; i < startedAllFlows; i++) {
//			LOGGER.error("org.acme.super.ExportExpection: There was a problem in Ares export!");
//			Thread.sleep( testLength*1000 / startedAllFlows );
//		}
	}


	private static String getIrrelevantMessage() {
		return irrelevantMessages.get(ThreadLocalRandom.current().nextInt(0, 4));
	}
	
}
