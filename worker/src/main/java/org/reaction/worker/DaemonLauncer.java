package org.reaction.worker;

import org.apache.commons.daemon.Daemon;
import org.apache.commons.daemon.DaemonContext;
import org.apache.commons.daemon.DaemonInitException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class DaemonLauncer implements Daemon {

	private static final Logger LOGGER = LoggerFactory.getLogger(DaemonLauncer.class);
	
    private Thread myThread; 
    private boolean stopped = false;
    private boolean lastOneWasATick = false;
   
    
    @Override
    public void init(DaemonContext daemonContext) throws DaemonInitException, Exception {
    	LOGGER.info("Calling the 'init' method of the DaemonLauncer.");
        /*
         * Construct objects and initialize variables here.
         * You can access the command line arguments that would normally be passed to your main() 
         * method as follows:
         */
        String[] args = daemonContext.getArguments();
        LOGGER.debug("The command line arguments are as follows {}", args);
       
        myThread = new Thread(){
            private long lastTick = 0;
           
            @Override
            public synchronized void start() {
            	DaemonLauncer.this.stopped = false;
                super.start();
            }

            @Override
            public void run() {            
                while(!stopped){
                    long now = System.currentTimeMillis();
                    if(now - lastTick >= 1000){
                    	LOGGER.debug(!lastOneWasATick ? "tick" : "tock");
                        lastOneWasATick = !lastOneWasATick;
                        lastTick = now; 
                    }
                }
            }
        };
    }

    
    @Override
    public void start() throws Exception {
    	LOGGER.info("Calling the 'start' method of the DaemonLauncer.");
        myThread.start();
    }

    
    @Override
    public void stop() throws Exception {
    	LOGGER.info("Calling the 'stop' method of the DaemonLauncer.");
        stopped = true;
        try{
            myThread.join(1000);
        }catch(InterruptedException e){
        	LOGGER.info("Exception occurred while trying to stop the daemon!", e);
            throw e;
        }
    }
   
    
    @Override
    public void destroy() {
    	LOGGER.info("Calling the 'destroy' method of the DaemonLauncer.");
        myThread = null;
    }
}