package integration;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.reaction.common.domain.Event;
import org.reaction.engine.WebInitializer;
import org.reaction.engine.mail.ReactionMailSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.http.MockHttpOutputMessage;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlGroup;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, classes = WebInitializer.class)
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-integrationtests.properties")
@ActiveProfiles("threadPool")
@SqlGroup({
    @Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:django-auth-data.sql"),
    //@Sql(executionPhase = ExecutionPhase.AFTER_TEST_METHOD, scripts = "classpath:afterTestRun.sql") 
})
public class Full {

	
	private MediaType contentType = new MediaType(MediaType.APPLICATION_JSON.getType(),
                                                  MediaType.APPLICATION_JSON.getSubtype(),
                                                  Charset.forName("utf8"));
	private HttpMessageConverter mappingJackson2HttpMessageConverter;
	
	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ReactionMailSender mockedReactionMailSender;
    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;	

    @Autowired
    void setConverters(HttpMessageConverter<?>[] converters) {
        this.mappingJackson2HttpMessageConverter = Arrays.asList(converters).stream()
										            .filter(hmc -> hmc instanceof MappingJackson2HttpMessageConverter)
										            .findAny()
										            .orElse(null);
        assertNotNull("the JSON message converter must not be null", this.mappingJackson2HttpMessageConverter);
    }
    
    
    @Test
    public void start() throws Exception {
    	String identifier = "1jfghg874hf65bhfg74hf6";
    	
    	// ---------------------------------------------------------------------------
    	// --------------------------- 1. report the event ---------------------------
    	// ---------------------------------------------------------------------------
    	Map<String, String> request = new HashMap<>();
    	request.put("message", "2017-06-28 11:39:44,515 INFO  [stdout] (ServerService Thread Pool -- 36) Caused by: java.lang.OutOfMemoryError: Java heap space");
    	request.put("logLevel", "ERROR");
    	request.put("uuid", identifier);
    	request.put("systmId", "3");

    	mockMvc.perform( post("/worker/event")
    					 .content(this.json(request))
    			         .contentType(contentType))
    	       .andDo(print())
    	       .andExpect(status().isOk());
    	// get the event id by the identifier
		MapSqlParameterSource parameters = new MapSqlParameterSource();
		parameters.addValue("identifier", identifier);    	
    	List<Map<String, Object>> resultSet = jdbcTemplate.queryForList("SELECT id FROM event WHERE identifier = :identifier", parameters);
    	String eventId = resultSet.get(0).get("ID").toString();

    	// ---------------------------------------------------------------------------
    	// --------------------------- 2. confirm the flow ---------------------------
    	// ---------------------------------------------------------------------------
    	request = new HashMap<>();
    	request.put("eventId", eventId);
    	request.put("byWhom", "vikhor");
    	
    	mockMvc.perform( post("/executionflow/approve") 
    					 .content(this.json(request))
    					 .contentType(contentType))
    		    .andDo(print())
    		    .andExpect(status().isOk());
    	
    	// ---------------------------------------------------------------------------
    	// --------------------------- 3.a. get the commands to be executed (stopping the DB)
    	// ---------------------------------------------------------------------------
    	String host = "urmlprod60";
    	MvcResult getCommandsResult = mockMvc.perform( get("/worker/command/"+host)
    			         .contentType(contentType))
    	       .andExpect( status().isOk() )
    	       .andExpect(jsonPath("$", hasSize(1)))
    	       .andExpect(jsonPath("$[0].eventLifeId", is("???")))
    	       .andExpect(jsonPath("$[0].command", is("???")))
    	       .andExpect(jsonPath("$[0].osUser", is("???")))
    	       .andExpect(jsonPath("$[0].outputPattern", is("???")));
    	// ---------------------------------------------------------------------------
    	// --------------------------- 3.b. sending back the result of the command ---
    	// ---------------------------------------------------------------------------
    	request = new HashMap<>();
    	request.put("eventLifeId", "111111111");
    	request.put("output", "????????????");
    	request.put("extractedValue", "????????????");
    	request.put("successful", "TRUE");
    	mockMvc.perform( post("/worker/command/result")
				        .content(this.json(request))
				        .contentType(contentType))
                .andDo(print())
                .andExpect(status().isOk());
    	
    	// ---------------------------------------------------------------------------
    	// --------------------------- 4.a. get the commands to be executed (stop Hermes SOA server 0)
    	// ---------------------------------------------------------------------------

    	// ---------------------------------------------------------------------------
    	// --------------------------- 4.b. sending back the result of the command ---
    	// ---------------------------------------------------------------------------

    	// ---------------------------------------------------------------------------
    	// --------------------------- 5.a. get the commands to be executed (stop Hermes SOA server 1)
    	// ---------------------------------------------------------------------------

    	// ---------------------------------------------------------------------------
    	// --------------------------- 5.b. sending back the result of the command ---
    	// ---------------------------------------------------------------------------

    	// verify
    	String[] recipients = {"ric.flair.wcw@gmail.com"};
    	
    	// sending mail that confirmation is needed
//    	ArgumentCaptor<String[]> captorRecipients = ArgumentCaptor.forClass(String[].class);
//    	ArgumentCaptor<String> captorSubject = ArgumentCaptor.forClass(String.class);
//    	ArgumentCaptor<String> captorEmailTemplate = ArgumentCaptor.forClass(String.class);
		verify(mockedReactionMailSender, times(3)).sendMail(eq(recipients), eq("a"), any(), any(), eq("b"));
//		assertEquals(recipients, captorRecipients.getValue());
//		assertEquals("a", captorSubject.getValue());
//		assertEquals("a", captorEmailTemplate.getValue());
		
    	// sending mail at the beginning of the flow
		verify(mockedReactionMailSender, times(1)).sendMail(eq(recipients), eq("Confirmation needed for the flow 'restart Hermes DB and app servers'"), any(), any(), eq("confirmationNeededMailTemplate"));

    	// sending mail at the end of the flow
		verify(mockedReactionMailSender, times(1)).sendMail(eq(recipients), eq("Confirmation needed for the flow 'restart Hermes DB and app servers'"), any(), any(), eq("confirmationNeededMailTemplate"));
    }


    protected String json(Object o) throws IOException {
        MockHttpOutputMessage mockHttpOutputMessage = new MockHttpOutputMessage();
        this.mappingJackson2HttpMessageConverter.write(o, MediaType.APPLICATION_JSON, mockHttpOutputMessage);
        return mockHttpOutputMessage.getBodyAsString();
    }

}