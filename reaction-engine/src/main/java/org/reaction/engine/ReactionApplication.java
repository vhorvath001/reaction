package org.reaction.engine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

@Configuration
@ComponentScan(basePackages = {"org.reaction.engine.collector.controller", 
		                       "org.reaction.engine.persistence.service",
		                       "org.reaction.engine.persistence.converter"})
@EnableAutoConfiguration
@ImportResource("classpath:applicationContext.xml")
public class ReactionApplication {


	public static void main(String[] args) {
		ApplicationContext ctx = SpringApplication.run(ReactionApplication.class, args);

//		System.out.println("Let's inspect the beans provided by Spring Boot:");
//
//		String[] beanNames = ctx.getBeanDefinitionNames();
//		Arrays.sort(beanNames);
//		for (String beanName : beanNames) {
//			System.out.println(beanName);
//		}
	}


//	@Bean
//	@Scope("singleton")
//	public ErrorSourceToDomainConverter<ErrorSourceEntity, ErrorSource> errorSourceToDomainConverter() {
//		return new ErrorSourceToDomainConverter<>();
//	}
} 