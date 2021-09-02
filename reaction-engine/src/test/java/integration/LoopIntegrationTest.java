package integration;

import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import integration.reactionWorker.ParentIntegrationTest;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.reaction.engine.WebInitializer;
import org.reaction.engine.persistence.service.TaskService;
import org.reaction.engine.persistence.service.impl.RepositoryTaskService;
import org.reaction.engine.scheduling.Scheduler;
import org.reaction.engine.scheduling.impl.ThreadPoolScheduler;
import org.reaction.engine.service.PlaceholderVariableService;
import org.reaction.engine.service.PlaceholderVariableServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlGroup;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import javax.mail.internet.MimeMessage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.CoreMatchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
@TestPropertySource(locations = "classpath:application-integrationtests.properties")
@ContextConfiguration(classes = {
        LoopIntegrationTest.TestConfig.class
})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = WebInitializer.class)
@AutoConfigureMockMvc
@SqlGroup({
        @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, scripts = {"classpath:sql/before-test-admin.sql", "classpath:sql/before-test-data-loop.sql"}),
        @Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, scripts = "classpath:sql/after-test.sql")
})
@ActiveProfiles(profiles = "singleThreadPool")
public class LoopIntegrationTest extends ParentIntegrationTest {


    private static final String EXECUTIONFLOW_START_MANUAL_URL = "/executionflow/start/manual";

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    private JSch mockedJSch;
    // for H2 management console UI -> debug - expressions : org.h2.tools.Server.startWebServer(((javax.sql.DataSource)context.getBean("dataSource")).getConnection())
	@Autowired
	private ApplicationContext context;


    @Before
    public void setUp() {
        Mockito.reset(mockedJSch, mockedJavaMailSender);
    }


    @Test
    public void startFlow() throws Exception {
        Session mockedSessionEmptyTempFolder = mock(Session.class);
        ChannelExec mockedChannelExecEmptyTempFolder = mock(ChannelExec.class);
        whenCallingSSHCommand(mockedSessionEmptyTempFolder, mockedChannelExecEmptyTempFolder, "Everything went fine.\nI deleted what had to be deleted.\n0", "");

        Session mockedSessionStopServerCycle0 = mock(Session.class);
        ChannelExec mockedChannelStopServerCycle0 = mock(ChannelExec.class);
        whenCallingSSHCommand(mockedSessionStopServerCycle0, mockedChannelStopServerCycle0, "The server will be stopped in a jiffy...\nThe server stopped successfully.\nCongratulations!\n0", "");
        Session mockedSessionStopServerCycle1 = mock(Session.class);
        ChannelExec mockedChannelStopServerCycle1 = mock(ChannelExec.class);
        whenCallingSSHCommand(mockedSessionStopServerCycle1, mockedChannelStopServerCycle1, "The server will be stopped in a jiffy...\nThe server stopped successfully.\nCongratulations!\n0", "");
        Session mockedSessionStopServerCycle2 = mock(Session.class);
        ChannelExec mockedChannelStopServerCycle2 = mock(ChannelExec.class);
        whenCallingSSHCommand(mockedSessionStopServerCycle2, mockedChannelStopServerCycle2, "The server will be stopped in a jiffy...\nThe server stopped successfully.\nCongratulations!\n0", "");

        MimeMessage mockedMimeMessage = mock(MimeMessage.class);
        whenCallingEmailSending(mockedMimeMessage);

        whenJschGetSession(mockedSessionEmptyTempFolder, mockedSessionStopServerCycle0, mockedSessionStopServerCycle1, mockedSessionStopServerCycle2);

        // --------------------------- starting the flow ---------------------------
        Map<String,Object> request = new HashMap<>();
        request.put("executionFlowId", 51);
        startTheFlow(request);

        // --------------------------- getting the commands to be executed and sending back the result ---------------------------
        // LOOP through hosts - index: 0
        String eventLifeId = getCommandsToBeExecutedByWorker("ACME1", "ACME1-SERVER", "tp64856");
        sendBackResult(eventLifeId);
        eventLifeId = getCommandsToBeExecutedByWorker("ACME1", "ACME2-SERVER", "tp64856");
        sendBackResult(eventLifeId);
        eventLifeId = getCommandsToBeExecutedByWorker("ACME1", "DO_NOT_RUN_ON_IT", "tp64856");
        sendBackResult(eventLifeId);
        // LOOP through hosts - index: 1
        eventLifeId = getCommandsToBeExecutedByWorker("ACME2", "ACME1-SERVER", "tp65789");
        sendBackResult(eventLifeId);
        eventLifeId = getCommandsToBeExecutedByWorker("ACME2", "ACME2-SERVER", "tp65789");
        sendBackResult(eventLifeId);
        eventLifeId = getCommandsToBeExecutedByWorker("ACME2", "DO_NOT_RUN_ON_IT", "tp65789");
        sendBackResult(eventLifeId);

        // verifying
        verify(mockedJSch, times(4)).getSession("tp64856", "ACME1", 22);
        verify(mockedJSch, times(4)).getSession("tp65789", "ACME2", 22);
        verify(mockedJSch, times(4)).getSession("notimportant", "DO_NOT_RUN_ON_IT", 22);

        verifyIfSSHCommandIsCalled(mockedSessionEmptyTempFolder, mockedChannelExecEmptyTempFolder, "secret1", "rm -f /tmp/*; echo $?", 3);
        verifyIfSSHCommandIsCalled(mockedSessionStopServerCycle0, mockedChannelStopServerCycle0, "secret1", "/wls-12/wls12213/user_projects/domains/" + "ACME1-SERVER" + "/bin/stopServer.sh; echo $?", 3);
        verifyIfSSHCommandIsCalled(mockedSessionStopServerCycle1, mockedChannelStopServerCycle1, "secret2", "/wls-12/wls12213/user_projects/domains/" + "ACME2-SERVER" + "/bin/stopServer.sh; echo $?", 3);
        verifyIfSSHCommandIsCalled(mockedSessionStopServerCycle2, mockedChannelStopServerCycle2, "secret3", "/wls-12/wls12213/user_projects/domains/" + "DO_NOT_RUN_ON_IT" + "/bin/stopServer.sh; echo $?", 3);

        verifyEmailSendingAboutSuccessfulRestartIsCalled();
        verifyEmailSendingAboutUnsuccessfulStopIsCalled();
        verifyEmailSendingAboutUnsuccessfulStartIsCalled();

        verifyNoMoreInteractions(mockedJSch, mockedJavaMailSender);
    }

    private void whenJschGetSession(Session mockedSessionEmptyTempFolder, Session mockedSessionStopServerCycle0, Session mockedSessionStopServerCycle1, Session mockedSessionStopServerCycle2) throws JSchException {
//        Answer<Session> answer = new Answer() {
//            private int count0 = 0;
//            private int count1 = 0;
//            private int count2 = 0;
//            public Session answer(InvocationOnMock invocation) {
//                String user = invocation.getArgumentAt(0, String.class);
//                String host = invocation.getArgumentAt(1, String.class);
//                Integer port = invocation.getArgumentAt(2, Integer.class);
//
//                if (user.equals("tp64856") && host.equals("ACME1") && port.intValue() == 22) {
//                    return count0 == 0 ? mockedSessionEmptyTempFolder :
//                           count0 == 1 ? mockedSessionStopServerCycle0 :
//                           count0++ == 2 ? mockedSessionStopServerCycle1 : mockedSessionStopServerCycle2;
//                } else if (user.equals("tp65789") && host.equals("ACME2") && port.intValue() == 22) {
//                    return count1 == 0 ? mockedSessionEmptyTempFolder :
//                           count1 == 1 ? mockedSessionStopServerCycle0 :
//                           count1++ == 2 ? mockedSessionStopServerCycle1 : mockedSessionStopServerCycle2;
//                } else if (user.equals("notimportant") && host.equals("DO_NOT_RUN_ON_IT") && port.intValue() == 22) {
//                    return count2 == 0 ? mockedSessionEmptyTempFolder :
//                           count2 == 1 ? mockedSessionStopServerCycle0 :
//                           count2++ == 2 ? mockedSessionStopServerCycle1 : mockedSessionStopServerCycle2;
//                } else {
//                    throw new RuntimeException("Unknown uer/host/port!");
//                }
//            }
//        };
//        when(mockedJSch.getSession(any(String.class), any(String.class), any())).thenAnswer(answer);

//        when(mockedJSch.getSession("tp64856", "ACME1", 22)).thenReturn(mockedSessionEmptyTempFolder, mockedSessionStopServerCycle0, mockedSessionStopServerCycle1, mockedSessionStopServerCycle2);
//        when(mockedJSch.getSession("tp65789", "ACME2", 22)).thenReturn(mockedSessionEmptyTempFolder, mockedSessionStopServerCycle0, mockedSessionStopServerCycle1, mockedSessionStopServerCycle2);
//        when(mockedJSch.getSession("notimportant", "DO_NOT_RUN_ON_IT", 22)).thenReturn(mockedSessionEmptyTempFolder, mockedSessionStopServerCycle0, mockedSessionStopServerCycle1, mockedSessionStopServerCycle2);

        when(mockedJSch.getSession(anyString(), anyString(), anyInt())).thenReturn(
                mockedSessionEmptyTempFolder, mockedSessionStopServerCycle0, mockedSessionStopServerCycle1, mockedSessionStopServerCycle2,
                mockedSessionEmptyTempFolder, mockedSessionStopServerCycle0, mockedSessionStopServerCycle1, mockedSessionStopServerCycle2,
                mockedSessionEmptyTempFolder, mockedSessionStopServerCycle0, mockedSessionStopServerCycle1, mockedSessionStopServerCycle2);
    }

    private void sendBackResult(String eventLifeId) throws Exception {
        Map<String, Object> request;
        // ---------------------------------------------------------------------------
        // --------------------------- sending back the result of the command (start the server): 1st cycle
        request = new HashMap<>();
        request.put("eventLifeId", eventLifeId);
        request.put("output", "Starting and ...\nThe server started successfully.\nDi-gi-sziii!");
        request.put("extractedValue", "successfully");
        request.put("successful", "TRUE");
        mockMvc.perform(post("/worker/command/result")
                .content(this.fromJson(request))
                .contentType(contentType)
                .headers(buildHttpHeaders(HttpMethod.POST, request, URL_PREFIX + "/worker/command/result")))
                .andExpect(status().isOk());
    }


    private String getCommandsToBeExecutedByWorker(String host, String server, String osUser) throws Exception {
        // ---------------------------------------------------------------------------
        // --------------------------- get the commands to be executed (start the server): 1st cycle
        // get the event life id
        List<Map<String, Object>> resultSet = jdbcTemplate.queryForList("SELECT id FROM event_life WHERE task_id = :task_id AND status = 'WAITING_FOR_EXECUTION'", new RequestBuilder().put("task_id", "239").build());
        String eventLifeId = resultSet.get(0).get("ID").toString();
        mockMvc.perform(post("/worker/command/" + host).contentType(contentType)
                .headers(buildHttpHeaders(HttpMethod.POST, null, URL_PREFIX + "/worker/command/" + host)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].eventLifeId", is(eventLifeId)))
                .andExpect(jsonPath("$[0].command", is("/wls-12/wls12213/user_projects/domains/" + server + "/bin/startServer.sh")))
                .andExpect(jsonPath("$[0].osUser", is(osUser)))
                .andExpect(jsonPath("$[0].outputPattern", is("The server started (?<VALUETOBEEXTRACTED>[a-z]+).")));
        return eventLifeId;
    }


    private void startTheFlow(Map<String, Object> request) throws Exception {
        mockMvc.perform(post(EXECUTIONFLOW_START_MANUAL_URL)
                        .content(this.fromJson(request))
                        .contentType(contentType)
                        .headers(buildHttpHeaders(HttpMethod.POST, request, URL_PREFIX + EXECUTIONFLOW_START_MANUAL_URL)))
               .andExpect(status().isOk());
    }


    private void verifyEmailSendingAboutSuccessfulRestartIsCalled() {
        ArgumentCaptor<MimeMessage> captorMimeMessage = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mockedJavaMailSender, times(4)).send(captorMimeMessage.capture());
    }

    private void verifyEmailSendingAboutUnsuccessfulStopIsCalled() {
        ArgumentCaptor<MimeMessage> captorMimeMessage = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mockedJavaMailSender, times(3)).send(captorMimeMessage.capture());
    }

    private void verifyEmailSendingAboutUnsuccessfulStartIsCalled() {
        ArgumentCaptor<MimeMessage> captorMimeMessage = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mockedJavaMailSender, times(2)).send(captorMimeMessage.capture());
    }

    private void whenCallingEmailSending(MimeMessage mockedMimeMessage) {
        when(mockedJavaMailSender.createMimeMessage()).thenReturn(new MimeMessage((javax.mail.Session) null));
    }


    private void verifyIfSSHCommandIsCalled(Session mockedSession, ChannelExec mockedChannelExec, String password, String command, int times) throws JSchException, IOException {
        verify(mockedSession, times(times)).openChannel("exec");
        verify(mockedSession, times(times)).setPassword(password.getBytes(StandardCharsets.UTF_8));
        verify(mockedSession, times(times)).connect();
        verify(mockedSession, times(times)).disconnect();
        verify(mockedChannelExec, times(times)).setCommand(command.getBytes(StandardCharsets.UTF_8));
        verify(mockedChannelExec, times(times)).connect();
        verify(mockedChannelExec, times(times)).disconnect();
        verify(mockedChannelExec, times(times)).getInputStream();
        verify(mockedChannelExec, times(times)).getErrStream();
    }

    private void whenCallingSSHCommand(Session mockedSession, ChannelExec mockedChannelExec, String commandOutput, String commandErrorOutput) throws JSchException, IOException {
        when(mockedSession.openChannel("exec")).thenReturn(mockedChannelExec);
        when(mockedChannelExec.getInputStream()).thenAnswer((Answer<InputStream>) invocation -> new ByteArrayInputStream(commandOutput.getBytes()));
        when(mockedChannelExec.getErrStream()).thenAnswer((Answer<InputStream>) invocation -> new ByteArrayInputStream(commandErrorOutput.getBytes()));
        when(mockedChannelExec.isClosed()).thenReturn(true);
    }


    @Configuration
    @ComponentScan(basePackages = {
            "org.reaction.engine.persistence.repository",
            "org.reaction.engine.persistence.service.impl",
            "org.reaction.engine.controller",
            "org.reaction.engine.persistence.service",
            "org.reaction.engine.persistence.converter",
            "org.reaction.engine.service",
            "org.reaction.engine.errors",
            "org.reaction.engine.notification",
            "org.reaction.engine.notification.message.converter",
            "org.reaction.engine.scheduling.utils"
    })
    static class TestConfig {

        @Primary
        @Bean
        public JSch jSch() {
            return mock(JSch.class);
        }

        @Primary
        @Bean
        public TaskService taskService() {
            return new RepositoryTaskService();
        }

        @Bean
        public Scheduler scheduler() {
            return new ThreadPoolScheduler();
        }
        @Bean
        public ThreadPoolTaskScheduler threadPoolTaskScheduler() {
            return new ThreadPoolTaskScheduler();
        }

        @Bean
        public PlaceholderVariableService placeholderVariableService() {
            return new PlaceholderVariableServiceImpl();
        }

        @Bean
        public JavaMailSender javaMailSender() {
            return mock(JavaMailSender.class);
        }
    }
}
