package integration;

import static com.jayway.restassured.RestAssured.get;
import static com.jayway.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.hsqldb.util.DatabaseManagerSwing;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.reaction.engine.ReactionApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.IntegrationTest;
import org.springframework.boot.test.SpringApplicationConfiguration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.test.context.jdbc.SqlGroup;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.web.WebAppConfiguration;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.restassured.RestAssured;
import com.jayway.restassured.http.ContentType;
import com.jayway.restassured.response.Response;


@RunWith(SpringJUnit4ClassRunner.class)
@SpringApplicationConfiguration(classes = ReactionApplication.class)
@WebAppConfiguration
@IntegrationTest("server.port:0")
@SqlGroup({
//    @Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:schema.sql"),
    @Sql(executionPhase = ExecutionPhase.BEFORE_TEST_METHOD, scripts = "classpath:db/data.sql")
//    ,@Sql(executionPhase = ExecutionPhase.AFTER_TEST_METHOD, scripts = "classpath:db/afterTestRun.sql") 
})
@ActiveProfiles("test")
public class FullIntegrationTest {

	
	@Value("${local.server.port}")
    private int port;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;	
	
	
	@Before
    public void setUp() {
		RestAssured.port = port;
		
//		org.hsqldb.util.DatabaseManagerSwing.main(new String[] {
//				  "--url",  "jdbc:hsqldb:mem:testdb", "--noexit"
//				});
	}
	
	
/*
 ******* TASK *******
id          ORDER           COMMAND         HOST        SLEEPTIME       IF_OPERATION       IF_VALUE       WORKFLOW_ID       PRIMARY_TASK_ID     SECONDARY_TASK_ID
0           0               df -kh            A                                                               0
1           1                                                           >                   90%               0
2           1.0             rm *              A                                                                                    1
3           1.1                                         3600                                                                       1
4           1.2             restart.sh        A                                                                                    1
5           1.0             df -kh            A                                                                                                        1
6           1.1                                                         >                   50%                                                        1
7           1.1.0                                       60                                                                         6
8           1.1.1           send_sms.sh       A                                                                                    6
9           2                                           600                                                   0
10          3               send_mail.sh      A                                                               0

0.external
1.if
    1.0.external
    1.1.sleeping
    1.2.external
  else
    1.0.external
    1.1.if
        1.1.0.sleeping
        1.1.1.external
2.sleeping
3.external	
 */
	
	
	@PostConstruct
	public void startDBManager() {
			
		//hsqldb
//		System.setProperty("java.awt.headless", "false");
//		DatabaseManagerSwing.main(new String[] { "--url", "jdbc:hsqldb:mem:testdb", "--user", "sa", "--password", "" });
	}
	
	
	@Test
	// workflow = 1; one event is needed but the workflow is pretty sophisticated
	public void testFullProcess_successful_oneEventIsNeeded() throws InterruptedException, SQLException, JsonParseException, JsonMappingException, IOException {
		// ********************** kicking through the whole process **********************
		String host1 = "ormlprap60";
		String host2 = "mail-group";
		Long systmId = 3l;
		// sending the exception from worker
		String message = "Internal Exception: java.sql.SQLException: Internal error: Cannot obtain XAConnection weblogic.common.resourcepool.ResourceDisabledException: Pool SOADataSource is Suspended, cannot allocate resources to applications..";
		String logLevel = "ERROR";
		reportEvent(systmId, message, logLevel);
		
		// 0. -> the external command is stored to database and the worker polls the engine after new commands => send a req
		Response response = checkCommand(host1);
		List<String> eventLifeIds = response.path("eventLifeId");
		List<String> commands = response.path("command");
		assertTrue(eventLifeIds.get(0) != null && eventLifeIds.get(0).length() > 0);
		assertEquals("df -kh", commands.get(0));
		// 0. -> sending back that it was successful and the result is 96
		setCommandResult(eventLifeIds.get(0), "96", true);
		
		Thread.sleep(100);
		// 1.0. -> send a req to get the command to be executed
		response = checkCommand(host1);
		eventLifeIds = response.path("eventLifeId");
		commands = response.path("command");
		assertTrue(eventLifeIds.get(0) != null && eventLifeIds.get(0).length() > 0);
		assertEquals("rm *", commands.get(0));
		// 1.0. -> sending back that it was successful (the result is empty)
		setCommandResult(eventLifeIds.get(0), "", true);

		Thread.sleep(100);
		// 1.2. -> send a req to get the command to be executed
		response = checkCommand(host1);
		eventLifeIds = response.path("eventLifeId");
		commands = response.path("command");
		assertTrue(eventLifeIds.get(0) != null && eventLifeIds.get(0).length() > 0);
		assertEquals("restart.sh", commands.get(0));
		// 1.2. -> sending back that it was successful (the result is empty)
		setCommandResult(eventLifeIds.get(0), "", true);

		Thread.sleep(100);
		// 3. -> send a req to get the command to be executed
		response = checkCommand(host2);
		eventLifeIds = response.path("eventLifeId");
		commands = response.path("command");
		assertTrue(eventLifeIds.get(0) != null && eventLifeIds.get(0).length() > 0);
		assertEquals("send_mail.sh", commands.get(0));
		// 3. -> sending back that it was successful (the result is empty)
		setCommandResult(eventLifeIds.get(0), "", true);
		
		// ********************** checking **********************
		// checking the database if the stored event and eventLife records look how I wanted
		// 		EVENT_LIFE
		ObjectMapper mapper = new ObjectMapper();
		List<Map<String, Object>> eventLifes = jdbcTemplate.queryForList("select * from EVENT_LIFE");
		
		//System.out.println("\n\n\n\n"+eventLifes+"\n\n\n\n");
		assertEquals(7, eventLifes.size());
		
		List<Map<String,?>> histories = mapper.readValue(eventLifes.get(0).get("HISTORY").toString(), new TypeReference<List<Map<String,?>>>(){});
		assertEquals(true, eventLifes.get(0).get("EXT_COMMAND_SUCCESSFUL"));
		assertEquals("96", eventLifes.get(0).get("RESULT"));
		assertEquals(3, histories.size());
		assertEquals("EXECUTION_STARTED", histories.get(2).get("eventStatus"));
		
		histories = mapper.readValue(eventLifes.get(6).get("HISTORY").toString(), new TypeReference<List<Map<String,?>>>(){});
		assertEquals(true, eventLifes.get(6).get("EXT_COMMAND_SUCCESSFUL"));
		assertEquals("", eventLifes.get(6).get("RESULT"));
		assertEquals(3, histories.size());
		assertEquals("EXECUTION_STARTED", histories.get(2).get("eventStatus"));
		
		// 		EVENT
		List<Map<String, Object>> events = jdbcTemplate.queryForList("select * from EVENT");
		
		//System.out.println("\n\n\n\n"+events+"\n\n\n\n");
		assertEquals(1, events.size());
		assertEquals(true, events.get(0).get("SUCCESSFUL"));
		assertEquals("ERROR", events.get(0).get("LOG_LEVEL"));
		assertEquals(3l, events.get(0).get("SYSTM_ID"));
		assertEquals(1l, events.get(0).get("ERROR_SOURCE_ID"));
		assertNotNull(events.get(0).get("ID"));
		assertNotNull(events.get(0).get("END_DATE"));
		assertNull(events.get(0).get("FIRST_EVENT_ARRIVED"));
		assertNotNull(events.get(0).get("IDENTIFIER"));
		assertNotNull(events.get(0).get("MESSAGE"));
		assertNotNull(events.get(0).get("START_DATE"));
	}


	@Test
	// workflow = 2; more events are needed but the workflow is simple
	public void testFullProcess_successful_moreEventsAreNeeded() throws InterruptedException, SQLException, JsonParseException, JsonMappingException, IOException {
		// ********************** kicking through the whole process **********************
		String host1 = "ormlprap60";
		String host2 = "mail-group";
		Long systmId = 3l;
		// sending the exception from worker
		String message = "javax.management.remote.rmi.RMIConnectionImpl.getAttribute(Ljavax.management.ObjectName;Ljava.lang.String;Ljavax.security.auth.Subject;)\njava.lang.NullPointerException.";
		String logLevel = "ERROR";
		reportEvent(systmId, message, logLevel);
		Thread.sleep(200);
		reportEvent(systmId, message, logLevel);
		Thread.sleep(200);
		reportEvent(systmId, message, logLevel);
		Thread.sleep(200);
		
		// 0. -> the external command is stored to database and the worker polls the engine after new commands => send a req
		Response response = checkCommand(host1);
		List<String> eventLifeIds = response.path("eventLifeId");
		List<String> commands = response.path("command");
		assertTrue(eventLifeIds.get(0) != null && eventLifeIds.get(0).length() > 0);
		assertEquals("restart.sh", commands.get(0));
		// 0. -> sending back that it was successful (the result is empty)
		setCommandResult(eventLifeIds.get(0), "", true);
		
		Thread.sleep(100);
		// 1.0. -> send a req to get the command to be executed
		response = checkCommand(host2);
		eventLifeIds = response.path("eventLifeId");
		commands = response.path("command");
		assertTrue(eventLifeIds.get(0) != null && eventLifeIds.get(0).length() > 0);
		assertEquals("send_mail.sh", commands.get(0));
		// 1.0. -> sending back that it was successful (the result is empty)
		setCommandResult(eventLifeIds.get(0), "", true);

		// ********************** checking **********************
		// checking the database if the stored event and eventLife records look how I wanted
		// 		EVENT_LIFE
		ObjectMapper mapper = new ObjectMapper();
		List<Map<String, Object>> eventLifes = jdbcTemplate.queryForList("select * from EVENT_LIFE");
		
		// 5 = 3 pieces of WAITING_FOR_OTHERS + 2 pieces of FINISHED
		assertEquals(5, eventLifes.size());
		
		assertEquals("WAITING_FOR_OTHERS", eventLifes.get(0).get("STATUS"));
		
		List<Map<String,?>> histories = mapper.readValue(eventLifes.get(4).get("HISTORY").toString(), new TypeReference<List<Map<String,?>>>(){});
		assertEquals(true, eventLifes.get(4).get("EXT_COMMAND_SUCCESSFUL"));
		assertEquals("", eventLifes.get(4).get("RESULT"));
		assertEquals(3, histories.size());
		assertEquals("EXECUTION_STARTED", histories.get(2).get("eventStatus"));
		
		// 		EVENT
		List<Map<String, Object>> events = jdbcTemplate.queryForList("select * from EVENT");
		
		System.out.println("\n\n\n\n"+events+"\n\n\n\n");
		assertEquals(1, events.size());
		assertEquals(true, events.get(0).get("SUCCESSFUL"));
		assertEquals("ERROR", events.get(0).get("LOG_LEVEL"));
		assertEquals(3l, events.get(0).get("SYSTM_ID"));
		assertEquals(2l, events.get(0).get("ERROR_SOURCE_ID"));
		assertNotNull(events.get(0).get("ID"));
		assertNotNull(events.get(0).get("END_DATE"));
		assertNotNull(events.get(0).get("FIRST_EVENT_ARRIVED"));
		assertNotNull(events.get(0).get("IDENTIFIER"));
		assertNotNull(events.get(0).get("MESSAGE"));
		assertNotNull(events.get(0).get("START_DATE"));
	}

	
	private void setCommandResult(String eventLifeId, String result, boolean successful) {
		Map<String,String> body = new HashMap<>();
		body.put("eventLifeId", eventLifeId);
		body.put("result", result);
		body.put("successful", Boolean.toString(successful));
		given()
			.body(body)
			.contentType(ContentType.JSON)
		.when()
			.post("/worker/commandResult")
		.then()
			.body(equalTo("OK"));
	}


	private Response checkCommand(String host) {
		Response response = get("/worker/command/"+host);
		response.then()
					.contentType(ContentType.JSON)
					.statusCode(200);
		return response;
	}


	private void reportEvent(Long systmId, String message, String logLevel) {
		Map<String, Object> body = new HashMap<>();
		body.put("systmId", systmId);
		body.put("message", message);
		body.put("logLevel", logLevel);
		given()
			.body(body)
			.contentType(ContentType.JSON)
		.when()
			.post("/worker/event")
		.then()
			.body(equalTo("OK"));
	}
	
}
