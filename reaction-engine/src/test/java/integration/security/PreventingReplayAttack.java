package integration.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.mail.Session;
import javax.mail.internet.MimeMessage;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.reaction.engine.WebInitializer;
import org.reaction.engine.controller.WorkerController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.test.context.jdbc.SqlGroup;
import org.springframework.test.context.junit4.SpringRunner;

import integration.ParentIntegrationTest;


@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, classes = WebInitializer.class)
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-integrationtests.properties")
@SqlGroup({
    @Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:before-test.sql"),
    @Sql(executionPhase = ExecutionPhase.AFTER_TEST_METHOD, scripts = "classpath:after-test.sql") 
})
@ContextConfiguration("classpath:applicationContext-int-test.xml")
public class PreventingReplayAttack extends ParentIntegrationTest {


	@Autowired
	private WorkerController workerController;
	
	
    @Test
    public void firingTheSameRequestTwice() throws Exception {
    	// ---------------------------------------------------------------------------
    	// --------------------- 1. report the event for the 1st time ----------------
    	// ---------------------------------------------------------------------------
    	Map<String, String> request = new HashMap<>();
    	String message = "2017-06-28 11:39:44,515 INFO  [stdout] (ServerService Thread Pool -- 36) Caused by: java.lang.OutOfMemoryError: Java heap space";
    	request.put("message", message);
    	request.put("logLevel", "ERROR");
    	request.put("uuid", "1jfghg874hf65bhfg74hf6");
    	request.put("systmId", "3");

    	HttpHeaders httpHeaders = buildHttpHeaders(HttpMethod.POST, request, URL_PREFIX + "/worker/event");
    	
    	mockMvc.perform( post("/worker/event")
    					 .content(this.fromJson(request))
    			         .contentType(contentType)
    			         .headers(httpHeaders))
    	       .andExpect(status().isOk());

    	// ---------------------------------------------------------------------------
    	// --------------------- 2. replaying the same HTTP request ------------------
    	// ---------------------------------------------------------------------------
    	mockMvc.perform( post("/worker/event")
          				 .content(this.fromJson(request))
          				 .contentType(contentType)
          				 .headers(httpHeaders))
	           .andExpect(status().isForbidden());
    }


    @Test
    public void firingTwoDifferentRequest() throws Exception {
    	// ---------------------------------------------------------------------------
    	// --------------------- 1. report the event ---------------------------------
    	// ---------------------------------------------------------------------------
    	Map<String, String> request = new HashMap<>();
    	String message = "2017-06-28 11:39:44,515 INFO  [stdout] (ServerService Thread Pool -- 36) Caused by: java.lang.OutOfMemoryError: Java heap space";
    	request.put("message", message);
    	request.put("logLevel", "ERROR");
    	request.put("uuid", "1jfghg874hf65bhfg74hf6");
    	request.put("systmId", "3");

    	mockMvc.perform( post("/worker/event")
    					 .content(this.fromJson(request))
    			         .contentType(contentType)
    			         .headers(buildHttpHeaders(HttpMethod.POST, request, URL_PREFIX + "/worker/event")))
    	       .andExpect(status().isOk());

    	// ---------------------------------------------------------------------------
    	// --------------------- 2. firing another HTTP request ----------------------
    	// ---------------------------------------------------------------------------
    	mockMvc.perform( post("/worker/event")
          				 .content(this.fromJson(request))
          				 .contentType(contentType)
          				 .headers(buildHttpHeaders(HttpMethod.POST, request, URL_PREFIX + "/worker/event")))
	           .andExpect(status().isOk());
    }

    
    @Test
    public void firingAnOldRequest() throws Exception {
    	// ---------------------------------------------------------------------------
    	// --------------------- 1. firing an old request ----------------------------
    	// ---------------------------------------------------------------------------
    	Map<String, String> request = new HashMap<>();
    	String message = "2017-06-28 11:39:44,515 INFO  [stdout] (ServerService Thread Pool -- 36) Caused by: java.lang.OutOfMemoryError: Java heap space";
    	request.put("message", message);
    	request.put("logLevel", "ERROR");
    	request.put("uuid", "1jfghg874hf65bhfg74hf6");
    	request.put("systmId", "3");

    	HttpHeaders httpHeaders = buildHttpHeaders(HttpMethod.POST, request, URL_PREFIX + "/worker/event");
    	httpHeaders.setDate(4);
    	
    	mockMvc.perform( post("/worker/event")
    					 .content(this.fromJson(request))
    			         .contentType(contentType)
    			         .headers(httpHeaders))
    	       .andExpect(status().isForbidden());
    }

    
    @After
	public void clearMocks() {
		Mockito.reset(mockedJavaMailSender);
		workerController.identifierCache.clear();
	}

}