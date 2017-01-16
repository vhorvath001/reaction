package org.reaction.worker.execution;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import org.reaction.worker.call.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

public class OSCommanExecutor {

	
	private static final String OS = System.getProperty("os.name").toLowerCase();
	private static final Logger LOGGER = LoggerFactory.getLogger(OSCommanExecutor.class);
	
	private boolean successful = false;
	private StringBuffer output = new StringBuffer();
	private StringBuffer error = new StringBuffer();
	
	@Value("${application.executor.execute_os_command}")
	private String executeOSCommand;
	
	
	public void execute(String command) throws IOException, InterruptedException {
		// 1. initialisation for command execution
		Process proc = callCommand(command);
		successful = proc.waitFor()==0 && proc.exitValue()==0;
		
		// 2. executing the command and getting the output/error
		BufferedReader stdInput = new BufferedReader(new InputStreamReader(proc.getInputStream()));
		BufferedReader stdError = new BufferedReader(new InputStreamReader(proc.getErrorStream()));
		// read the output from the command
		String s = null;
		
I don't like that the output is returned as string -> I might need List<String>  ????
		
		while ((s = stdInput.readLine()) != null) {
			output.append(s);
		}
		// read any errors from the attempted command
		while ((s = stdError.readLine()) != null) {
		    error.append(s);
		}
	}

	
	private Process callCommand(String command) throws IOException {
		Process proc = null;
		String[] cmd = new String[]{executeOSCommand, command};
		
		if (isUnix()) {
			String[] env = {"PATH=/bin:/usr/bin/"};
			LOGGER.info("I will execute the following Unix command: {} {}\nEnvironment: {}", executeOSCommand, command, env);
			proc = Runtime.getRuntime().exec(cmd, env);
		} else {
			LOGGER.info("I will execute the following non-Unix command: {} {}", executeOSCommand, command);
			proc = Runtime.getRuntime().exec(cmd);
		}
		LOGGER.info("The OS command is executed.", proc);
		
		return proc;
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
		
		
		String command = "ls -l /local";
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


    private static boolean isWindows() {
        return (OS.indexOf("win") >= 0);
    }

    private static boolean isMac() {
        return (OS.indexOf("mac") >= 0);
    }

    private static boolean isUnix() {
        return (OS.indexOf("nix") >= 0 || OS.indexOf("nux") >= 0 || OS.indexOf("aix") > 0 );
    }

    private static boolean isSolaris() {
        return (OS.indexOf("sunos") >= 0);
    }
    
    
	public boolean isSuccessful() {
		return successful;
	}

	public String getOutput() {
		return isSuccessful() ? output.toString() : error.toString();
	}

	
	
}