package org.reaction.engine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.web.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;
import org.springframework.web.WebApplicationInitializer;


//@EnableWebMvc
@Configuration
@ComponentScan(basePackages = {"org.reaction.engine.collector.controller", 
		                       "org.reaction.engine.persistence.service",
		                       "org.reaction.engine.persistence.converter",
		                       "org.reaction.engine.service"})
@EnableAutoConfiguration
@ImportResource("classpath:applicationContext.xml")
public class WebInitializer extends SpringBootServletInitializer implements WebApplicationInitializer {

	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(WebInitializer.class);
	}

	public static void main(String[] args) throws Exception {
		SpringApplication.run(WebInitializer.class, args);
	}

}
