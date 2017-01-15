package org.reaction.worker.log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadFactory;

import org.reaction.common.contants.Constants;
import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.domain.Systm;
import org.reaction.worker.call.RestClient;
import org.reaction.worker.inputstream.TailInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.apache.commons.io.monitor.FileAlterationListener;
import org.apache.commons.io.monitor.FileAlterationMonitor;
import org.apache.commons.io.monitor.FileAlterationObserver;

public class LogReader implements Runnable, FileAlterationListener {

	//private static ClassPathXmlApplicationContext APPLICATION_CONTEXT = new ClassPathXmlApplicationContext(Constants.APPLICATION_CONTEXT_PATH);
	private static final Logger LOGGER = LoggerFactory.getLogger(LogReader.class);

	private RestClient restClient = null;
	private Systm systm = null;
	private long previousPos = 0;

	private FileAlterationMonitor monitor;
	
	private LogAnalyzer logAnalyzer;
	
	@Override
	public void run() {
		LOGGER.info("The LogReader thread has been started!\n{}", systm);
		
		// http://stackoverflow.com/questions/37442784/java-file-tailer-implementation
		try {
			
			// before start watching store the previous position
			previousPos = new File(systm.getLogPath()).length();
			System.out.println("+++++++++"+previousPos);
			
			// checking if the file is changed
			startMonitoring(systm.getLogPath());
		
		
		
		
		
		
		
		
		
//		try (
//				// initialising the InputStream
//				TailInputStream tailInputStream = (TailInputStream) APPLICATION_CONTEXT.getBean("tailInputStream",
//						new File(systm.getLogPath()));
//				InputStreamReader readerIn = new InputStreamReader(tailInputStream);
//				BufferedReader in = new BufferedReader(readerIn);) {
//			List<String> readLines = new ArrayList<>();
//
//			LOGGER.debug("shouldRun = {}", shouldRun);
//			LOGGER.trace("tailInputStream = {}", tailInputStream);
//			// the thread has to run until the systm exists in the
//			// storage.observedSystems (e.g. if the systm (logfile) was removed
//			// on server side then it doesn't have to be watched anymore)
//			while (shouldRun) {
//				// reading all the lines from file that have just been written
//				String line = null;
//				while ((line = in.readLine()) != null && !line.isEmpty()) {
//					LOGGER.debug("line = {}", line);
//					readLines.add(line);
//				}
//				LOGGER.debug("readLines = {}", readLines);
//
//				// searching for the header in readLines, getting the log level
//				// and sending the log message if level >= systm.logLevel
//				LogAnalyzer logAnalyzer = (LogAnalyzer) APPLICATION_CONTEXT.getBean("logAnalyzer", systm);
//				readLines.stream().forEach(l -> {
//					if (logAnalyzer.process(l)) {
//						// examine the log level and send if it has to be sent
//						LogLevelEnum logLevel = LogLevelEnum.convert(logAnalyzer.getLogLevel().toUpperCase());
//						LOGGER.debug("{} isHigerOrEqual {}", logLevel, systm.getLogLevel());
//						if (logLevel.isHigerOrEqual(systm.getLogLevel())) {
//							// send it to the engine
//							restClient.reportEvent(l, logLevel, systm.getId());
//						}
//					}
//				});
//
//				readLines.clear();
//				// waiting for a 5 sec: if too low value -> the application
//				// cannot write the whole log to the file before the reading,
//				// too high value: big delay
//				Thread.sleep(5000);
//			}
		} catch (Throwable t) {
			LOGGER.error("Error while running the LogReader! \n{}\n{}", systm, t);
		}
	}

	
	private void startMonitoring(String logFilePath) throws Exception {
        final File logFile = new File(logFilePath);
		FileAlterationObserver fao = new FileAlterationObserver(new File(logFile.getParent()), new FileFilter() {
	        public boolean accept(File file) {
	            return file.equals(logFile);
	        }
	    });

		monitor = new FileAlterationMonitor(100);

		fao.addListener(this);
		monitor.addObserver(fao);
		
		monitor.start();

	    // Use daemon thread to avoid thread leakage
	    monitor.setThreadFactory(new ThreadFactory() {
	        public Thread newThread(Runnable runnable) {
	            Thread t = new Thread(runnable);
	            t.setDaemon(true);
	            t.setName("reaction-"+logFile.getName()+"-file-monitor-thread");
	            return t;
	        }
	    });
	}

	public void stop() {
		try {
			monitor.stop();
		} catch (Exception e) {
			LOGGER.error("I cannot stop the file monitoring!", e);
		}
	}

	public LogReader setSystm(Systm systm) {
		this.systm = systm;
		return this;
	}

	public void setRestClient(RestClient restClient) {
		this.restClient = restClient;
	}

	public static void main(String[] args) {
		LogReader logReader = new LogReader();
		logReader.setSystm(Systm.builder().logPath("c:\\downloads\\for_reaction.txt").build());
		new Thread(logReader).start();
	}


	@Override
	public void onStart(FileAlterationObserver observer) {
		//LOGGER.debug("The onStart is fired. {}", observer);
	}

	@Override
	public void onDirectoryCreate(File directory) {
		LOGGER.debug("The onDirectoryCreate is fired. {}", directory);
	}

	@Override
	public void onDirectoryChange(File directory) {
		LOGGER.debug("The onDirectoryChange is fired. {}", directory);
	}

	@Override
	public void onDirectoryDelete(File directory) {
		LOGGER.debug("The onDirectoryDelete is fired. {}", directory);		
	}

	@Override
	public void onFileCreate(File file) {
		LOGGER.debug("The onFileCreate is fired. {}", file);
	}

	@Override
	public void onFileChange(File file) {
		LOGGER.debug("The onFileChange is fired. {}", file);
		
		// if the file is changed then 
		try {
			//       open the file
			InputStream is = new FileInputStream(file);
			BufferedReader reader = new BufferedReader(new InputStreamReader(is,"UTF-8"));
			//       go to the previous position
			reader.skip(previousPos);
			
			//       reading till the end of file
			String line = null;
			List<String> lines = new ArrayList<>();
			while ( (line = reader.readLine()) != null) {
				if (line.length() > 0) {
					lines.add(line);
				}
			}
			
			//       give the read content to the LogAnalyzer
			processLines(lines);
					
			//       close the file
			reader.close();
		
			//       store the current position as previous one
			previousPos = file.length();
		} catch(IOException ioe) {
			LOGGER.error("Problem occured while handling the file " + file.getName(), ioe);
		}
	}

	@Override
	public void onFileDelete(File file) {
		LOGGER.debug("The onFileDelete is fired. {}", file);
	}

	@Override
	public void onStop(FileAlterationObserver observer) {
		//LOGGER.debug("The onStop is fired. {}", observer);
	}
	
	
	private void processLines(List<String> lines) {
		if (lines.size() == 0) {
			return;
		}
		// searching for the header in readLines, getting the log level
		// and sending the log message if level >= systm.logLevel
		//LogAnalyzer logAnalyzer = (LogAnalyzer) APPLICATION_CONTEXT.getBean("logAnalyzer", systm);
		logAnalyzer.setSystm(systm);
		lines.stream().forEach(l -> {
			if (logAnalyzer.process(l)) {
				// examine the log level and send if it has to be sent
				LogLevelEnum logLevel = LogLevelEnum.convert(logAnalyzer.getLogLevel().toUpperCase());
				LOGGER.debug("{} isHigerOrEqual {}", logLevel, systm.getLogLevel());
				if (logLevel.isHigerOrEqual(systm.getLogLevel())) {
					// send it to the engine
					restClient.reportEvent(l, logLevel, systm.getId());
				}
			}
		});
	}


	public void setLogAnalyzer(LogAnalyzer logAnalyzer) {
		this.logAnalyzer = logAnalyzer;
	}
}