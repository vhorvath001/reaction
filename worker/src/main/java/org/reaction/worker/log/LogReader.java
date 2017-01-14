package org.reaction.worker.log;

import java.io.BufferedReader;
import java.io.File;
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

import org.reaction.common.contants.Constants;
import org.reaction.common.contants.LogLevelEnum;
import org.reaction.common.domain.Systm;
import org.reaction.worker.call.RestClient;
import org.reaction.worker.inputstream.TailInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class LogReader implements Runnable, FileChangedListener {

	//private static ClassPathXmlApplicationContext APPLICATION_CONTEXT = new ClassPathXmlApplicationContext(Constants.APPLICATION_CONTEXT_PATH);
	private static final Logger LOGGER = LoggerFactory.getLogger(LogReader.class);

	private RestClient restClient = null;
	private Systm systm = null;
	private boolean shouldRun = true;
	private long previousPos = 0;

	
	@Override
	public void run() {
		LOGGER.info("The LogReader thread has been started!\n{}", systm);
		
		// http://stackoverflow.com/questions/37442784/java-file-tailer-implementation
		try {
			
			// before start watching store the previous position
			previousPos = new File(systm.getLogPath()).length();
			System.out.println("+++++++++"+previousPos);
			
			// checking if the file is changed
			startMonitoring(systm.getLogPath(), this);
		
		
		
		
		
		
		
		
		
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

	
	@Override
	public void onChange(String logPath) throws IOException {
System.out.println("onchange, previousPos:"+previousPos);
		// if the file is changed then 
		//       open the file
		File logFile = new File(logPath);
		InputStream is = new FileInputStream(logFile);
		BufferedReader reader = new BufferedReader(new InputStreamReader(is,"UTF-8"));
		//       go to the previous position
		reader.skip(previousPos);
		
		//       reading till the end of file
		String line = null;
		while ( (line = reader.readLine()) != null) {
			if (line.length() > 0) {
				System.out.println(line);
			}
		}
		
		
		//       give the read content to the LogAnalyzer
		//?????????? 
				
		//       close the file
		reader.close();
		
		//       store the current position as previous one
		while (!logFile.exists()) {
			System.out.println("not exist");
		}
		previousPos = logFile.length();
		System.out.println("---------"+previousPos);
	}


	private void startMonitoring(String logFilePath, FileChangedListener listener) throws IOException, InterruptedException {
		File logFile = new File(logFilePath);
		final Path path = FileSystems.getDefault().getPath(logFile.getParent());;
		try (final WatchService watchService = FileSystems.getDefault().newWatchService()) {
		    final WatchKey watchKey = path.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY, StandardWatchEventKinds.ENTRY_CREATE);
		    while (true) {
		        final WatchKey wk = watchService.take();
		        for (WatchEvent<?> event : wk.pollEvents()) {
System.out.println("event:"+event.count()+"  "+event.kind()+"  "+event.context());
		            //we only register "ENTRY_MODIFY" so the context is always a Path.
		            final Path changed = (Path) event.context();
		            if (changed.endsWith(logFile.getName())) {
		                listener.onChange(logFilePath);
		            }
		        }
		        // reset the key
		        boolean valid = wk.reset();
		        if (!valid) {
		            System.out.println("Key has been unregisterede");
		        }
		    }
		}
	}

	public void stop() {
		this.shouldRun = false;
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
}