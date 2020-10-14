package org.reaction.engine.service;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.reaction.common.contants.DataTypeEnum;
import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.InputSourceType;
import org.reaction.common.domain.Systm;
import org.reaction.common.exception.ReactionConfigurationException;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.service.ErrorDetectorService;
import org.reaction.engine.persistence.service.InputSourceTypeService;
import org.reaction.engine.persistence.service.SystmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.StreamUtils;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.*;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.xml.xpath.XPathExpressionException;

import static org.assertj.core.api.Assertions.fail;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.ExecutionFlow;

@RunWith(SpringRunner.class)
public class DefaultEventProcessingServiceTest {

	@Autowired
	private DefaultEventProcessingService instance;
	
	@MockBean
	private InputSourceTypeService mockedInputSourceTypeService;
    @MockBean
    private SystmService mockedSystmService;
    @MockBean
    private ErrorDetectorService mockedErrorDetectorService;
    @MockBean
    private EventMachineService mockedEventMachineService;
    @Captor
    private ArgumentCaptor<Event> captorEvent;

    
	@Test
	public void testProcess_successful_json() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
		String uuid = "uuid";
		String inputSourceTypeCode = "splunk8";
		InputSourceType inputSourceType = InputSourceType.builder().code(inputSourceTypeCode)
                                                                   .name("Splunk 8")
                                                                   .pathToErrorMessage("$.result._raw")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"$.result.host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"$.result.source\"}]")
                                                                   .dataType(DataTypeEnum.JSON).build();
        List<Systm> systms = Collections.singletonList(Systm.builder().id(0l)
                                                                      .identifiers("{\"Log file\": \"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log\", \"Host\": \"localhost\"}").build());
        ExecutionFlow executionFlow = ExecutionFlow.builder().build();
        ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow).build();
		String requestBody = readFile("integrationTest/otherInput/Splunk-req.json");
		
		// setting the expectations for mocks
		when(mockedInputSourceTypeService.getInputSourceTypeByCode(inputSourceTypeCode)).thenReturn(inputSourceType);
        when(mockedSystmService.getSystmByInputSourceType(inputSourceType)).thenReturn(systms);
        when(mockedErrorDetectorService.search(any(Event.class))).thenReturn(errorDetector);

		// call the method to be tested
        HttpStatus httpStatus = instance.process(inputSourceTypeCode, requestBody, uuid);
		
		// check and verify
        assertEquals(HttpStatus.CREATED, httpStatus);
		verify(mockedEventMachineService, times(1)).processEvent(captorEvent.capture());
		assertEquals(systms.get(0).getId(), captorEvent.getValue().getSystmId());
        assertEquals(EventInitiatorEnum.BY_EXTERNAL_SOURCE, captorEvent.getValue().getInitiatedBy());
        assertEquals(uuid, captorEvent.getValue().getIdentifier());
        assertEquals("2019-07-25 15:25:40.393 ERROR [org.reaction.engine.ReactionApplication:53]  - Error occured while stopping the application context! java.lang.NullPointerException: ", captorEvent.getValue().getMessage());
        assertEquals(errorDetector, captorEvent.getValue().getErrorDetector());
        assertEquals(executionFlow, captorEvent.getValue().getExecutionFlow());
        verifyNoMoreInteractions(mockedEventMachineService);
	}
	
	
    @Test
    public void testProcess_successful_xml() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String inputSourceTypeCode = "xmlinput";
        InputSourceType inputSourceType = InputSourceType.builder().code(inputSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap=\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        List<Systm> systms = Collections.singletonList(Systm.builder().id(0l)
                                                                      .identifiers("{\"Log file\": \"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log\", \"Host\": \"localhost\"}").build());
        ExecutionFlow executionFlow = ExecutionFlow.builder().build();
        ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow).build();
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedInputSourceTypeService.getInputSourceTypeByCode(inputSourceTypeCode)).thenReturn(inputSourceType);
        when(mockedSystmService.getSystmByInputSourceType(inputSourceType)).thenReturn(systms);
        when(mockedErrorDetectorService.search(any(Event.class))).thenReturn(errorDetector);

        // call the method to be tested
        HttpStatus httpStatus = instance.process(inputSourceTypeCode, requestBody, uuid);
        
        // check and verify
        assertEquals(HttpStatus.CREATED, httpStatus);
        verify(mockedEventMachineService, times(1)).processEvent(captorEvent.capture());
        assertEquals(systms.get(0).getId(), captorEvent.getValue().getSystmId());
        assertEquals(EventInitiatorEnum.BY_EXTERNAL_SOURCE, captorEvent.getValue().getInitiatedBy());
        assertEquals(uuid, captorEvent.getValue().getIdentifier());
        assertEquals("2019-07-25 15:25:40.393 ERROR [org.reaction.engine.ReactionApplication:53]  - Error occured while stopping the application context! java.lang.NullPointerException: ", captorEvent.getValue().getMessage());
        assertEquals(errorDetector, captorEvent.getValue().getErrorDetector());
        assertEquals(executionFlow, captorEvent.getValue().getExecutionFlow());
        verifyNoMoreInteractions(mockedEventMachineService);
    }
    
    
    @Test
    public void testProcess_unsuccessful_xml_noInputSourceType() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String inputSourceTypeCode = "xmlinput";
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedInputSourceTypeService.getInputSourceTypeByCode(inputSourceTypeCode)).thenReturn(null);

        // call the method to be tested
        try {
            instance.process(inputSourceTypeCode, requestBody, uuid);
            fail("ReactionRuntimeException should have been thrown!");
        } catch(ReactionRuntimeException e) {
            assertEquals(String.format("The input source type '%s' doesn't exist!", inputSourceTypeCode), e.getMessage());
        }
        verifyZeroInteractions(mockedEventMachineService);
    }

    
    @Test
    public void testProcess_unsuccessful_xml_invalidNamespace() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String inputSourceTypeCode = "xmlinput";
        InputSourceType inputSourceType = InputSourceType.builder().code(inputSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedInputSourceTypeService.getInputSourceTypeByCode(inputSourceTypeCode)).thenReturn(inputSourceType);

        // call the method to be tested
        try {
            instance.process(inputSourceTypeCode, requestBody, uuid);
            fail("ReactionConfigurationException should have been thrown!");
        } catch(ReactionConfigurationException e) {
            assertEquals("The namespace text doesn't contain an equal sign!", e.getMessage());
        }
        verifyZeroInteractions(mockedEventMachineService);
    }

    
    @Test
    public void testProcess_unsuccessful_xml_invalidXML() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String inputSourceTypeCode = "xmlinput";
        InputSourceType inputSourceType = InputSourceType.builder().code(inputSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap=\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        String requestBody = "not really...";
        
        // setting the expectations for mocks
        when(mockedInputSourceTypeService.getInputSourceTypeByCode(inputSourceTypeCode)).thenReturn(inputSourceType);

        // call the method to be tested
        try {
            instance.process(inputSourceTypeCode, requestBody, uuid);
            fail("ReactionRuntimeException should have been thrown!");
        } catch(ReactionRuntimeException e) {
            assertEquals("Error occured when unmarhalling the request to XML!", e.getMessage());
        }
        verifyZeroInteractions(mockedEventMachineService);
    }

    
    @Test
    public void testProcess_unsuccessful_xml_moreMatchingSystems() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String inputSourceTypeCode = "xmlinput";
        InputSourceType inputSourceType = InputSourceType.builder().code(inputSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap=\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        List<Systm> systms = new ArrayList<>();
        systms.add(Systm.builder().id(0l)
                                  .identifiers("{\"Log file\": \"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log\", \"Host\": \"localhost\"}").build());
        systms.add(Systm.builder().id(0l)
                                  .identifiers("{\"Log file\": \"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log\", \"Host\": \"localhost\"}").build());
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedInputSourceTypeService.getInputSourceTypeByCode(inputSourceTypeCode)).thenReturn(inputSourceType);
        when(mockedSystmService.getSystmByInputSourceType(inputSourceType)).thenReturn(systms);

        // call the method to be tested
        try {
            instance.process(inputSourceTypeCode, requestBody, uuid);
            fail("ReactionConfigurationException should have been thrown!");
        } catch(ReactionConfigurationException e) {
            assertEquals(String.format("More than lowest level system are found but only one is expected!"), e.getMessage());
        }
        verifyZeroInteractions(mockedEventMachineService);
    }

    
    @Test
    public void testProcess_unsuccessful_xml_noMatchingSystem() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String inputSourceTypeCode = "xmlinput";
        InputSourceType inputSourceType = InputSourceType.builder().code(inputSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap=\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        List<Systm> systms = new ArrayList<>();
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedInputSourceTypeService.getInputSourceTypeByCode(inputSourceTypeCode)).thenReturn(inputSourceType);
        when(mockedSystmService.getSystmByInputSourceType(inputSourceType)).thenReturn(systms);

        // call the method to be tested
        try {
            instance.process(inputSourceTypeCode, requestBody, uuid);
            fail("ReactionRuntimeException should have been thrown!");
        } catch(ReactionRuntimeException e) {
            assertEquals(String.format("No system could be found for the specific input source type and the identifiers!"), e.getMessage());
        }
        verifyZeroInteractions(mockedEventMachineService);
    }

    
    @Test
    public void testProcess_unsuccessful_xml_noErrorDetector() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String inputSourceTypeCode = "xmlinput";
        InputSourceType inputSourceType = InputSourceType.builder().code(inputSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap=\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        List<Systm> systms = Collections.singletonList(Systm.builder().id(0l)
                                                                      .identifiers("{\"Log file\": \"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log\", \"Host\": \"localhost\"}").build());
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedInputSourceTypeService.getInputSourceTypeByCode(inputSourceTypeCode)).thenReturn(inputSourceType);
        when(mockedSystmService.getSystmByInputSourceType(inputSourceType)).thenReturn(systms);
        when(mockedErrorDetectorService.search(any(Event.class))).thenReturn(null);

        // call the method to be tested
        HttpStatus httpStatus = instance.process(inputSourceTypeCode, requestBody, uuid);
        
        // check and verify
        assertEquals(HttpStatus.OK, httpStatus);
        verifyZeroInteractions(mockedEventMachineService);
    }

    
    protected String readFile(String path) throws IOException {
		return StreamUtils.copyToString(new ClassPathResource(path).getInputStream(), Charset.defaultCharset());
	}


    @Configuration
    @Import(DefaultEventProcessingService.class)
    static class Config {
    
        @Bean
        public ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }

}
