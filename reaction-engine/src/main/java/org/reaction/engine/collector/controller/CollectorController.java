package org.reaction.engine.collector.controller;


import org.reaction.common.domain.Event;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class CollectorController {

	
//	@RequestMapping(value = "test", method = RequestMethod.GET)
//	public Map<String, String> test() { 
//		//IntStream.range(0, 13)
//		return IntStream.generate(() -> ThreadLocalRandom.current().nextInt(600000000))
//				        .limit(2)
//				        .boxed()
//				        .collect(Collectors.toMap(i -> "a"+i, i -> Integer.toString(i)));
//	}
	
	
	@RequestMapping(value = "event", method = RequestMethod.POST)
	public void reportEvent(Event event) {
		
	}
	
}
