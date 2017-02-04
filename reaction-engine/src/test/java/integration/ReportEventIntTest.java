package integration;

import static org.junit.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.reaction.engine.WebInitializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, classes = WebInitializer.class)
@Sql("/db/data.sql")
@ActiveProfiles("threadPool")
public class ReportEventIntTest {

	
	@Autowired
    private TestRestTemplate restTemplate;
	
	
	@Test
	public void reportEvent() {
		Map<String, String> eventMap = new HashMap<>();
		
		ResponseEntity<String> responseEntity = this.restTemplate.postForEntity("/worker/event", eventMap, String.class);
		
		assertEquals("OK", responseEntity.getBody());
	}
}
