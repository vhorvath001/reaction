package org.reaction.worker.execution;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

public class OSCommanExecutor {

	
	private static final String OS = System.getProperty("os.name").toLowerCase();
	private static final Logger LOGGER = LoggerFactory.getLogger(OSCommanExecutor.class);
	
	private boolean successful = false;
	private StringBuffer output = new StringBuffer();
	private String extractedOutput = null;
	private StringBuffer error = new StringBuffer();
	
	private Runtime runtime;
	
	@Value("${application.executor.execute_os_command}")
	private String executeOSCommand;
	
	/*
	 * The outputPattern must contain a named capturing group with the name of VALUE_TO_BE_EXTRACTED, eg. 
	 * 			.* [a-zA-Z0-9]* (?<VALUETOBEEXTRACTED>[0-9*]) - [a-zA-Z0-9]* .*
	 */
	public void execute(String command, String osUser, String outputPattern) throws IOException, InterruptedException {
		// 1. Initialization for command execution
		Process proc = callCommand(command, osUser);
		successful = proc.waitFor()==0 && proc.exitValue()==0;
		LOGGER.info("The OS command is executed. successful={}, process=", successful, proc);
		
		// 2. executing the command and getting the output/error
		BufferedReader stdInput = new BufferedReader(new InputStreamReader(proc.getInputStream()));
		BufferedReader stdError = new BufferedReader(new InputStreamReader(proc.getErrorStream()));
		// read the output from the command
		Pattern pattern = null;
		if (successful && outputPattern != null) { 
			pattern = Pattern.compile(outputPattern);
		}
		String line = null;
		while ((line = stdInput.readLine()) != null) {
			if (successful) {
				// if the output pattern is null (no reg expr) then restrieve only the first line
				if (outputPattern == null) {
					extractedOutput = line;
					break;
				} else {
					Matcher matcher = pattern.matcher(line);
					if (matcher.find()) {
						extractedOutput = matcher.group("VALUETOBEEXTRACTED");
					}
				}
			} else {
				output.append(line).append("\n");
			}
		}
		// read any errors from the attempted command
		while ((line = stdError.readLine()) != null) {
		    error.append(line).append("\n");
		}
		LOGGER.debug("The standard output:\n{}", output);
		LOGGER.debug("The extracted output:\n{}", extractedOutput);
		if (error.length() > 0) {
			LOGGER.warn("The error output:\n{}", error);
		}
	}

	
	private Process callCommand(final String _command, final String osUser) throws IOException {
		Process proc = null;
		String command = _command;
		
		if (isUnix()) {
			String[] env = {"PATH=/bin:/usr/bin/"};
			if (osUser != null && !osUser.isEmpty()) {
				// sudo -u vikhor bash -c "cd /home/vikhor/projects/nevisidm && /opt/adnhome/scripts/ant.sh container-stop"
				// sudo -u [USER] bash -c "[COMMAND]"
				command = "sudo -u " + osUser + " bash -c \"" + command + "\"";
			}
			String[] cmd = new String[]{executeOSCommand, command};
			LOGGER.info("I will execute the following Unix command: \n{} {}\nEnvironment: {}", executeOSCommand, command, env);
			proc = runtime.exec(cmd, env);
		} else {
			// TODO not handled here if osUser is set!!
			String[] cmd = new String[]{executeOSCommand, command};
			LOGGER.info("I will execute the following non-Unix command: {} {}", executeOSCommand, command);
			proc = runtime.exec(cmd);
		}
		
		return proc;
	}


//	public static void main(String[] args) throws Exception {
////		Process proc = Runtime.getRuntime().exec("cmd /c dir -p");
////		System.out.println(proc.waitFor());
////		System.out.println(proc.exitValue());
////		System.out.println(proc.getOutputStream());
////		
////		String line;
////		BufferedReader input = new BufferedReader(new InputStreamReader(proc.getInputStream()));
////		while ((line = input.readLine()) != null) {
////			System.out.println(line);
////		}
////		input.close();
//		
//		
//		String command = "ls -l /local";
//		Runtime rt = Runtime.getRuntime();
//		Process proc = rt.exec(command);
//
//		System.out.println(proc.waitFor());
//		System.out.println(proc.exitValue());
//		
//		BufferedReader stdInput = new BufferedReader(new InputStreamReader(proc.getInputStream()));
//		BufferedReader stdError = new BufferedReader(new InputStreamReader(proc.getErrorStream()));
//
//		// read the output from the command
//		System.out.println("Here is the standard output of the command:\n");
//		String s = null;
//		while ((s = stdInput.readLine()) != null) {
//		    System.out.println(s);
//		}
//
//		// read any errors from the attempted command
//		System.out.println("Here is the standard error of the command (if any):\n");
//		while ((s = stdError.readLine()) != null) {
//		    System.out.println(s);
//		}
//		
//	}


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
		return isSuccessful() ? 
				extractedOutput :
				(error.length() != 0 ? error.toString() : output.toString());
	}


	public void setRuntime(Runtime runtime) {
		this.runtime = runtime;
	}

	
	
}