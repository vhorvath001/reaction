package org.reaction.worker;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;

import org.reaction.worker.inputstream.TailInputStream;

public class LogReader {

	
	public static void main(String[] args) throws IOException {
		TailInputStream tailIn = new TailInputStream(new File("c:\\test.txt"));
	    InputStreamReader readerIn = new InputStreamReader(tailIn);
	    BufferedReader in = new BufferedReader(readerIn);

	    String line = null;
	    while ((line = in.readLine()) != null) {
	      System.out.println(line);
	    }		
	}
	
}
