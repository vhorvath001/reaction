package org.reaction.engine;

import java.util.ArrayList;
import java.util.List;

import org.reaction.engine.security.filter.EncryptionFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.embedded.EmbeddedServletContainerFactory;
import org.springframework.boot.context.embedded.tomcat.TomcatEmbeddedServletContainerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;
import org.springframework.web.WebApplicationInitializer;


@Configuration
@ImportResource({"classpath:applicationContext.xml", "classpath:securityContext.xml"})
@ComponentScan(basePackages = {"org.reaction.engine.controller", 
		                       "org.reaction.engine.persistence.service",
		                       "org.reaction.engine.persistence.converter",
		                       "org.reaction.engine.service",
		                       "org.reaction.engine.scheduling.utils"})
@EnableAutoConfiguration
public class WebInitializer extends SpringBootServletInitializer implements WebApplicationInitializer {

	
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(WebInitializer.class);
	}

	
	public static void main(String[] args) throws Exception {
		SpringApplication.run(WebInitializer.class, args);
	}
	
	
//	@Bean
//	public FilterRegistrationBean encryptionFilterRegistration() {
//		FilterRegistrationBean registrationBean = new FilterRegistrationBean();
//		
//		EncryptionFilter encryptionFilter = new EncryptionFilter();
//		registrationBean.setFilter(encryptionFilter);
//		
//		List<String> match = new ArrayList<>();
//		match.add("/*");
//		registrationBean.setUrlPatterns(match);
//		
//		registrationBean.setOrder(1);
//		
//		return registrationBean;
//	}
	
}