package integration.otherInput;

import integration.reactionWorker.ParentIntegrationTest;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.domain.Event;
import org.reaction.engine.WebInitializer;
import org.reaction.engine.service.EventMachineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.test.context.jdbc.SqlGroup;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@RunWith(SpringRunner.class)
@TestPropertySource(locations = "classpath:application-integrationtests.properties")
@ContextConfiguration(locations = "classpath:applicationContext-int-test.xml", classes = {
		Full_Splunk.TestConfig.class
})
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, classes = WebInitializer.class)
@AutoConfigureMockMvc
@SqlGroup({
    @Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = {"classpath:sql/before-test-admin.sql", "classpath:sql/before-test-splunk.sql"}),
    @Sql(executionPhase = ExecutionPhase.AFTER_TEST_METHOD, scripts = "classpath:sql/after-test.sql")
})
public class Full_Splunk extends ParentIntegrationTest {

	
	@Autowired
	private EventMachineService mockedEventMachineService;
	private String url = "/notification/event";
	
	
	@Test
	// not checking the EventMachineService as it is already checked in integration.reactionWorker
	public void successful() throws Exception {
		// preparing the request to be sent
    	String errorMessage = "2019-07-25 15:25:40.393 ERROR [org.reaction.engine.ReactionApplication:53]  - Error occured while stopping the application context! java.lang.NullPointerException: ";

    	String request = readFile("integrationTest/otherInput/Splunk-req.json");
    	
    	// firing the JSON request
    	mockMvc.perform( post(url + "/splunk8")
							 .content(request)
							 .servletPath(url + "/splunk8")
					         .contentType(contentType))
			             .andExpect(status().isCreated());
    	
    	// checking the HTTP code and if the EventMachineService is called
    	ArgumentCaptor<Event> captorEvent = ArgumentCaptor.forClass(Event.class);
    	verify(mockedEventMachineService, times(1)).processEvent(captorEvent.capture());
    	assertEquals(3, captorEvent.getValue().getSystmId().intValue());
    	assertEquals(EventInitiatorEnum.BY_EXTERNAL_SOURCE, captorEvent.getValue().getInitiatedBy());
    	assertNotNull(captorEvent.getValue().getIdentifier());
    	assertEquals(errorMessage, captorEvent.getValue().getMessage());
    	assertEquals(1, captorEvent.getValue().getErrorDetector().getId().intValue());
    	assertEquals(1, captorEvent.getValue().getExecutionFlow().getId().intValue());
	}
	
	
	@Test
	public void missingInputSourceType( ) throws Exception {
    	// firing the JSON request
    	mockMvc.perform( post(url)
							 .content("s")
							 .servletPath(url)
					         .contentType(contentType))
			             .andExpect(status().isUnauthorized());		
	}


	@Test
	public void invalidInputSourceType() throws Exception {
		// preparing the request to be sent
		String request = readFile("integrationTest/otherInput/Splunk-req.json");

		// firing the JSON request
		mockMvc.perform( post(url + "/ssssplunk8")
				.content(request)
				.servletPath(url + "/ssssplunk8")
				.contentType(contentType))
				.andExpect(status().isBadRequest());
	}


	@Test
    public void invalidBasicAuthPassword() throws Exception {
        // preparing the request to be sent
        String request = readFile("integrationTest/otherInput/Splunk-req.json");
        
        // firing the JSON request
        mockMvc.perform( post(url + "/splunk8_BASIC_AUTH")
                             .content(request)
                             .servletPath(url + "/splunk8_BASIC_AUTH")
				             .header("Authorization", "Basic cmljX2ZsYWlyOmRpZmZlcmVudA==")
                             .contentType(contentType))
                         .andExpect(status().isUnauthorized());
    }


	@Test
	public void invalidSecret() throws Exception {
		// preparing the request to be sent
		String request = readFile("integrationTest/otherInput/Splunk-req.json");

		// firing the JSON request
		mockMvc.perform( post(url + "/splunk8_SECRET?secret=ric_flair")
				.content(request)
				.servletPath(url + "/splunk8_SECRET")
				.contentType(contentType))
				.andExpect(status().isUnauthorized());
	}


	@Configuration
	static class TestConfig {
		
		@Primary
		@Bean
		public EventMachineService eventMachineService() {
			return Mockito.mock(EventMachineService.class);
		}
	}
}
