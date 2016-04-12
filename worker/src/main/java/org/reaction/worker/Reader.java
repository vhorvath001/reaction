package org.reaction.worker;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;

import org.reaction.worker.inputstream.TailInputStream;

public class Reader {

	
	public static void main(String[] args) throws IOException, InterruptedException {
		while (true) {
			// 1. getting the info from the engine for the specific host
			
			// 2. start the Log Reader thread(s) -> only if it is new log file
			//    if the log path is changed then stop the thread with the same name and start a new one
			//    if the system name doesn't arrive for a running thread then it was deleted so stop the thread
			
			// 3. waiting for 10 mins
			Thread.sleep(10 * 60 * 1000);
		}
	}
	
}
