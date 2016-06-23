package org.reaction.engine.scheduling.utils;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@WebListener
public class ReactionSchedulingServletContextListener implements ServletContextListener {

	
	@Autowired 
	private ThreadPoolTaskScheduler scheduler;
	
	@Override
	public void contextInitialized(ServletContextEvent sce) {
	}

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		if (scheduler != null) {
			scheduler.shutdown();
		}
		//scheduler.setAwaitTerminationSeconds(awaitTerminationSeconds);
	}

}
