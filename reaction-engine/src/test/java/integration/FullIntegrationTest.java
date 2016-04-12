package integration;

import static com.jayway.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

import java.util.HashMap;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.reaction.engine.ReactionApplication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.IntegrationTest;
import org.springframework.boot.test.SpringApplicationConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.test.context.jdbc.SqlGroup;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.web.WebAppConfiguration;

import com.jayway.restassured.RestAssured;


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
	
	
	@Before
    public void setUp() {
		RestAssured.port = port;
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
	@Test
	public void testFullProcess() {
		// sending the exception from worker
		Map<String, String> letter = new HashMap<>();
		letter.put("host", "ormlprap60");
		letter.put("message", "Internal Exception: java.sql.SQLException: Internal error: Cannot obtain XAConnection weblogic.common.resourcepool.ResourceDisabledException: Pool SOADataSource is Suspended, cannot allocate resources to applications..");

		given().
        	body(letter).
        	contentType("application/json").
		when()
			.post("/worker/event").
		then()
			.body(containsString("OK"));
		// 
	}
	
}
