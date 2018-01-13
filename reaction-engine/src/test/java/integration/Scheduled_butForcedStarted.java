package integration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.mail.Message;
import javax.mail.Session;
import javax.mail.internet.MimeMessage;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.reaction.common.contants.Constants;
import org.reaction.common.domain.MaintenanceWindow;
import org.reaction.engine.WebInitializer;
import org.reaction.engine.scheduling.ScheduledRunnable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.test.context.jdbc.SqlGroup;
import org.springframework.test.context.junit4.SpringRunner;


@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, classes = WebInitializer.class)
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-integrationtests.properties")
@SqlGroup({
    @Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:before-test.sql"),
    @Sql(executionPhase = ExecutionPhase.AFTER_TEST_METHOD, scripts = "classpath:after-test.sql") 
})
@ContextConfiguration("classpath:applicationContext-int-test.xml")
public class Scheduled_butForcedStarted extends ParentIntegrationTest {

	
	@Autowired
	@Qualifier("mockedThreadPoolTaskScheduler")
	private ThreadPoolTaskScheduler mockedThreadPoolTaskScheduler;
	
	
    // executing the 'stop Hermes DB and app servers' execution flow (see data-sql-images/stop Hermes DB and app servers.png)
    //    - without maintenance window (I emptied it) => no scheduling
    //    - no error
	//    - no full test but only till the first command
	//    ok, the issue is as follows: there is an infinite loop as isInMaintenanceWindow(...) will be always false in DefaultExecutionFlowMachineService and it schedules the event again and again
	//      I tried to resolve the problem (MaintenanceWindow and SystmService cannot be mocked; cannot update the SYSTM table either as the update is in a different transaction and it doesn't have any 
	//         effect on the main one) but no success -> likely I won't be able to test the ScheduleRunnable => that's why I added the ugly workaround to MaintenanceWindow	
    @Test
    public void start() throws Exception {
    	String identifier = "1jfghg874hf65bhfg74hf6000";
    	
		// create the expectations for the mocks
    	//   for mockedJavaMailSender
    	Session session = null;
    	when(mockedJavaMailSender.createMimeMessage()).then(inv -> new MimeMessage(session));
    	//   for mockedThreadPoolTaskScheduler
    	Mockito.doAnswer(new Answer<Void>() {
			@Override
			public Void answer(InvocationOnMock invocation) throws Throwable {
				ScheduledRunnable scheduledRunnable = invocation.getArgumentAt(0, ScheduledRunnable.class);
				
				MaintenanceWindow.isAlwaysInMaintenanceWindow = true;
				scheduledRunnable.run();
				MaintenanceWindow.isAlwaysInMaintenanceWindow = false;
				return null;
			}
		}).when(mockedThreadPoolTaskScheduler).schedule(any(Runnable.class), any(Date.class));
    	
    	
    	// ---------------------------------------------------------------------------
    	// --------------------------- 1. report the event ---------------------------
    	// ---------------------------------------------------------------------------
    	Map<String, String> request = new HashMap<>();
    	String message = "2017-06-28 11:39:44,515 INFO  [stdout] (ServerService Thread Pool -- 36) Caused by: java.lang.OutOfMemoryError: Java heap space";
    	request.put("message", message);
    	request.put("logLevel", "ERROR");
    	request.put("uuid", identifier);
    	request.put("systmId", "3");

    	mockMvc.perform( post("/worker/event")
    					 .content(this.fromJson(request))
    			         .contentType(contentType)
    			         .headers(buildHttpHeaders(HttpMethod.POST, request, URL_PREFIX + "/worker/event")))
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
    	
    	mockMvc.perform( post("/executionflow/approve_and_forced_start") 
    					 .content(this.fromJson(request))
    					 .contentType(contentType)
    					 .headers(buildHttpHeaders(HttpMethod.POST, request, URL_PREFIX + "/executionflow/approve_and_forced_start")))
    		    .andExpect(status().isOk());
    	
    	// ---------------------------------------------------------------------------
    	// --------------------------- Verifying -------------------------------------
    	// ---------------------------------------------------------------------------
    	//                                 the mock
		verify(mockedJavaMailSender, times(3)).createMimeMessage();
		ArgumentCaptor<MimeMessage> captorMimeMessages = ArgumentCaptor.forClass(MimeMessage.class);
		verify(mockedJavaMailSender, times(3)).send(captorMimeMessages.capture());
		
    	// sending a mail to administrators that confirmation is needed
		assertEquals("Confirmation needed for the flow 'stop Hermes DB and app servers'", captorMimeMessages.getAllValues().get(0).getSubject());
		assertEquals(Constants.MAIL_FROM, (captorMimeMessages.getAllValues().get(0).getFrom()[0]).toString());
		assertEquals("ric.flair.wcw@gmail.com", captorMimeMessages.getAllValues().get(0).getRecipients(Message.RecipientType.TO)[0].toString());
		// sending mail at the beginning of the flow 
		assertEquals("Hermes PROD will be stopped", captorMimeMessages.getAllValues().get(1).getSubject());
		assertEquals(Constants.MAIL_FROM, (captorMimeMessages.getAllValues().get(1).getFrom()[0]).toString());
		assertEquals("viktor.horvath@adnovum.hu", captorMimeMessages.getAllValues().get(1).getRecipients(Message.RecipientType.TO)[0].toString());
		// send a mail to administrators that execution flow is started
		assertEquals("The execution flow 'stop Hermes DB and app servers' has just started!", captorMimeMessages.getAllValues().get(2).getSubject());
		assertEquals(Constants.MAIL_FROM, (captorMimeMessages.getAllValues().get(2).getFrom()[0]).toString());
		assertEquals("viktor.horvath@adnovum.hu", captorMimeMessages.getAllValues().get(2).getRecipients(Message.RecipientType.TO)[0].toString());
		
		verify(mockedThreadPoolTaskScheduler, times(0)).schedule(any(ScheduledRunnable.class), any(Date.class));
		
    	verifyNoMoreInteractions(mockedJavaMailSender);
    	
    	//                                 the database
    	checkDbAtEnd(identifier, message);
    }


	private void checkDbAtEnd(String identifier, String message) throws IOException {
		// check the EVENT table
		List<Map<String,Object>> result = jdbcTemplate.queryForList("SELECT * FROM event", new MapSqlParameterSource());
    	assertEquals(1, result.size());
    	
    	Map<String,Object> rec = result.get(0);
    	assertNull(rec.get("END_DATE"));
    	assertNull(rec.get("FIRST_EVENT_ARRIVED"));
    	assertEquals(identifier, rec.get("IDENTIFIER"));
    	assertEquals("BY_LOG", rec.get("INITIATED_BY"));
    	assertEquals("ERROR", rec.get("LOG_LEVEL"));
    	assertEquals(message, rec.get("MESSAGE"));
    	assertNull(rec.get("MULTIPLE_EVENTS_COUNTER"));
    	assertNull(rec.get("REASON"));
    	assertNotNull(rec.get("START_DATE"));
    	assertEquals("STARTED", rec.get("STATUS"));
    	assertEquals(2l, rec.get("ERROR_DETECTOR_ID"));
    	assertEquals(1l, rec.get("EXECUTION_FLOW_ID"));
    	assertNull(rec.get("SCHEDULED_EXECUTION_FLOW_ID"));
    	assertEquals(3l, rec.get("SYSTM_ID"));
    	
		// check the EVENT_LIFE table
    	result = jdbcTemplate.queryForList("SELECT * FROM event_life ORDER BY id", new MapSqlParameterSource());
    	assertEquals(4, result.size());
    	// CONFIRMATION_NEEDED
    	assertEquals("CONFIRMATION_NEEDED", result.get(0).get("STATUS"));
    	assertEquals(-2, result.get(0).get("ORDR"));
    	assertNull(result.get(0).get("TASK_ID"));
    	assertNull(result.get(0).get("BY_WHOM"));
    	List<Map<String,?>> history = toJson(result.get(0).get("HISTORY").toString(), List.class);
    	assertEquals(1, history.size());
    	assertEquals("CONFIRMATION_NEEDED", history.get(0).get("eventStatus"));
    	// CONFIRMATION is done
    	assertEquals("CONFIRMED_AND_FORCED_START", result.get(1).get("STATUS"));
    	assertEquals(-2, result.get(1).get("ORDR"));
    	assertNull(result.get(1).get("TASK_ID"));
    	assertEquals("vikhor", result.get(1).get("BY_WHOM"));
    	history = toJson(result.get(1).get("HISTORY").toString(), List.class);
    	assertEquals(1, history.size());
    	assertEquals("CONFIRMED_AND_FORCED_START", history.get(0).get("eventStatus"));
    	// send mail at the beginning
    	assertEquals("FINISHED", result.get(2).get("STATUS"));
    	assertEquals(0, result.get(2).get("ORDR"));
    	assertEquals(2l, result.get(2).get("TASK_ID"));
    	assertNull(result.get(2).get("BY_WHOM"));
    	history = toJson(result.get(2).get("HISTORY").toString(), List.class);
    	assertEquals(2, history.size());
    	assertEquals("STARTED", history.get(0).get("eventStatus"));
    	assertEquals("FINISHED", history.get(1).get("eventStatus"));
    	// stopping DB
    	assertEquals("WAITING_FOR_EXECUTION", result.get(3).get("STATUS"));
    	assertEquals(1, result.get(3).get("ORDR"));
    	assertEquals(1l, result.get(3).get("TASK_ID"));
    	assertNull(result.get(3).get("BY_WHOM"));
    	assertNull(result.get(3).get("EXT_COMMAND_SUCCESSFUL"));
    	assertNull(result.get(3).get("EXTRACTED_VALUE"));
    	assertNull(result.get(3).get("OUTPUT"));
    	history = toJson(result.get(3).get("HISTORY").toString(), List.class);
    	assertEquals(2, history.size());
    	assertEquals("STARTED", history.get(0).get("eventStatus"));
    	assertEquals("WAITING_FOR_EXECUTION", history.get(1).get("eventStatus"));
	}


	@After
	public void clearMocks() {
		Mockito.reset(mockedJavaMailSender);
	}

}