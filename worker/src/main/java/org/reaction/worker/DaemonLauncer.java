package org.reaction.worker;

import java.util.Arrays;

import org.apache.commons.daemon.Daemon;
import org.apache.commons.daemon.DaemonContext;
import org.apache.commons.daemon.DaemonInitException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;


public class DaemonLauncer implements Daemon {

	private static final Logger LOGGER = LoggerFactory.getLogger(DaemonLauncer.class);
	private static final ApplicationContext APPLICATION_CONTEXT = new ClassPathXmlApplicationContext("applicationContext.xml");
	
	private ReaderWorker reader = (ReaderWorker) APPLICATION_CONTEXT.getBean("reader");
	private ExecutorWorker executor = (ExecutorWorker) APPLICATION_CONTEXT.getBean("executor");
	
    private Thread readerThread = null;
    private Thread executorThread = null;
    private String workerType = null;
    
    @Override
    public void init(DaemonContext daemonContext) throws DaemonInitException, Exception {
    	LOGGER.info("Calling the 'init' method of the DaemonLauncer.");

    	// checking the argument
        String[] args = daemonContext.getArguments();
        LOGGER.debug("The command line arguments are {}", Arrays.toString(args));
        if (args.length != 1 || (!args[0].equals("reader") && !args[0].equals("executor"))) {
        	throw new IllegalArgumentException("I expected one argument (reader/executor) but got " + Arrays.toString(args) + "!");
        } else {
        	workerType = args[0];
        }
       
        // creating the threads
        readerThread = new Thread() {
            @Override
            public void run() {
            	try {
					reader.start();
				} catch (InterruptedException e) {
					LOGGER.error("Exception while running the reader worker!", e);
					throw new RuntimeException(e);
				}
            }
        };
        executorThread = new Thread() {
            @Override
            public void run() {
            	try {
					executor.start();
				} catch (InterruptedException e) {
					LOGGER.error("Exception while running the reader worker!", e);
					throw new RuntimeException(e);
				}
            }
        };
    }

    
    @Override
    public void start() throws Exception {
    	LOGGER.info("Calling the 'start' method of the DaemonLauncer. workerType={}", workerType);
    	if (workerType.equals("reader")) {
    		readerThread.start();
    	} else {
    		executorThread.start();
    	}
    }

    
    @Override
    public void stop() throws Exception {
    	LOGGER.info("Calling the 'stop' method of the DaemonLauncer. workerType={}", workerType);
        try {
	    	if (workerType.equals("reader")) {
	    		reader.stop();
	        	readerThread.join(2000);
	    	} else {
	    		executor.stop();
	    		executorThread.join(2000);
	    	}
        } catch(InterruptedException e){
        	LOGGER.info("Exception occurred while trying to stop the daemon!", e);
            throw e;
        }
    }
   
    
    @Override
    public void destroy() {
    	LOGGER.info("Calling the 'destroy' method of the DaemonLauncer.");
    	readerThread = null;
    }


}