package org.reaction.worker.execution;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class OSCommanExecutor {

	
	private boolean successful = false;
	private StringBuffer output = new StringBuffer();
	private StringBuffer error = new StringBuffer();
	
	
	public void execute(String command) throws IOException, InterruptedException {
		// 1. initialisation for command execution
		Runtime rt = Runtime.getRuntime();
		Process proc = rt.exec(command);
		successful = proc.waitFor()==0 && proc.exitValue()==0;
		
		// 2. executing the command and getting the output/error
		BufferedReader stdInput = new BufferedReader(new InputStreamReader(proc.getInputStream()));
		BufferedReader stdError = new BufferedReader(new InputStreamReader(proc.getErrorStream()));
		// read the output from the command
		String s = null;
		while ((s = stdInput.readLine()) != null) {
			output.append(s);
		}
		// read any errors from the attempted command
		System.out.println("Here is the standard error of the command (if any):\n");
		while ((s = stdError.readLine()) != null) {
		    error.append(s);
		}
	}

	
	public static void main(String[] args) throws Exception {
//		Process proc = Runtime.getRuntime().exec("cmd /c dir -p");
//		System.out.println(proc.waitFor());
//		System.out.println(proc.exitValue());
//		System.out.println(proc.getOutputStream());
//		
//		String line;
//		BufferedReader input = new BufferedReader(new InputStreamReader(proc.getInputStream()));
//		while ((line = input.readLine()) != null) {
//			System.out.println(line);
//		}
//		input.close();
		
		
		String command = "cmd /c dir *";
		Runtime rt = Runtime.getRuntime();
		Process proc = rt.exec(command);

		System.out.println(proc.waitFor());
		System.out.println(proc.exitValue());
		
		BufferedReader stdInput = new BufferedReader(new InputStreamReader(proc.getInputStream()));
		BufferedReader stdError = new BufferedReader(new InputStreamReader(proc.getErrorStream()));

		// read the output from the command
		System.out.println("Here is the standard output of the command:\n");
		String s = null;
		while ((s = stdInput.readLine()) != null) {
		    System.out.println(s);
		}

		// read any errors from the attempted command
		System.out.println("Here is the standard error of the command (if any):\n");
		while ((s = stdError.readLine()) != null) {
		    System.out.println(s);
		}
		
	}


	public boolean isSuccessful() {
		return successful;
	}

	public String getOutput() {
		return isSuccessful() ? output.toString() : error.toString();
	}

	
}