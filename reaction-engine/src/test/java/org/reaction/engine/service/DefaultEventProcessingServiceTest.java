package org.reaction.engine.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.reaction.common.contants.DataTypeEnum;
import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.domain.*;
import org.reaction.common.exception.ReactionConfigurationException;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.service.ErrorDetectorService;
import org.reaction.engine.persistence.service.EventSourceTypeService;
import org.reaction.engine.persistence.service.EventSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.StreamUtils;

import javax.xml.xpath.XPathExpressionException;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.fail;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

@RunWith(SpringRunner.class)
public class DefaultEventProcessingServiceTest {

	@Autowired
	private DefaultEventProcessingService instance;
	
	@MockBean
	private EventSourceTypeService mockedEventSourceTypeService;
    @MockBean
    private EventSourceService mockedEventSourceService;
    @MockBean
    private ErrorDetectorService mockedErrorDetectorService;
    @MockBean
    private EventMachineService mockedEventMachineService;
    @Captor
    private ArgumentCaptor<Event> captorEvent;

    
	@Test
	public void testProcess_successful_json() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
		String uuid = "uuid";
		EventSourceType eventSourceType = EventSourceType.builder().code("splunk8")
                                                                   .name("Splunk 8")
                                                                   .pathToErrorMessage("$.result._raw")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"$.result.host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"$.result.source\"}]")
                                                                   .dataType(DataTypeEnum.JSON).build();
        List<EventSource> eventSources = Collections.singletonList(EventSource.builder().id(0l)
                                                                      .identifiers("{\"logfile\": \"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log\", \"host\": \"localhost\"}").build());
        ExecutionFlow executionFlow = ExecutionFlow.builder().build();
        ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow).build();
		String requestBody = readFile("integrationTest/otherInput/Splunk-req.json");
		
		// setting the expectations for mocks
        when(mockedEventSourceService.getEventSourceByEventSourceType(eventSourceType)).thenReturn(eventSources);
        when(mockedErrorDetectorService.search(any(Event.class))).thenReturn(errorDetector);

		// call the method to be tested
        HttpStatus httpStatus = instance.process(eventSourceType, requestBody, uuid);
		
		// check and verify
        assertEquals(HttpStatus.CREATED, httpStatus);
		verify(mockedEventMachineService, times(1)).processEvent(captorEvent.capture());
		assertEquals(eventSources.get(0).getId(), captorEvent.getValue().getEventSourceId());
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
        String eventSourceTypeCode = "xmlinput";
        EventSourceType eventSourceType = EventSourceType.builder().code(eventSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap=\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        List<EventSource> eventSources = Collections.singletonList(EventSource.builder().id(0l)
                                                                      .identifiers("{\"logfile\": \"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log\", \"host\": \"localhost\"}").build());
        ExecutionFlow executionFlow = ExecutionFlow.builder().build();
        ErrorDetector errorDetector = ErrorDetector.builder().executionFlow(executionFlow).build();
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedEventSourceTypeService.getEventSourceTypeByCode(eventSourceTypeCode)).thenReturn(eventSourceType);
        when(mockedEventSourceService.getEventSourceByEventSourceType(eventSourceType)).thenReturn(eventSources);
        when(mockedErrorDetectorService.search(any(Event.class))).thenReturn(errorDetector);

        // call the method to be tested
        HttpStatus httpStatus = instance.process(eventSourceType, requestBody, uuid);
        
        // check and verify
        assertEquals(HttpStatus.CREATED, httpStatus);
        verify(mockedEventMachineService, times(1)).processEvent(captorEvent.capture());
        assertEquals(eventSources.get(0).getId(), captorEvent.getValue().getEventSourceId());
        assertEquals(EventInitiatorEnum.BY_EXTERNAL_SOURCE, captorEvent.getValue().getInitiatedBy());
        assertEquals(uuid, captorEvent.getValue().getIdentifier());
        assertEquals("2019-07-25 15:25:40.393 ERROR [org.reaction.engine.ReactionApplication:53]  - Error occured while stopping the application context! java.lang.NullPointerException: ", captorEvent.getValue().getMessage());
        assertEquals(errorDetector, captorEvent.getValue().getErrorDetector());
        assertEquals(executionFlow, captorEvent.getValue().getExecutionFlow());
        verifyNoMoreInteractions(mockedEventMachineService);
    }
    

    @Test
    public void testProcess_unsuccessful_xml_invalidNamespace() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String eventSourceTypeCode = "xmlinput";
        EventSourceType eventSourceType = EventSourceType.builder().code(eventSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedEventSourceTypeService.getEventSourceTypeByCode(eventSourceTypeCode)).thenReturn(eventSourceType);

        // call the method to be tested
        try {
            instance.process(eventSourceType, requestBody, uuid);
            fail("ReactionConfigurationException should have been thrown!");
        } catch(ReactionConfigurationException e) {
            assertEquals("The namespace text doesn't contain an equal sign!", e.getMessage());
        }
        verifyZeroInteractions(mockedEventMachineService);
    }

    
    @Test
    public void testProcess_unsuccessful_xml_invalidXML() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String eventSourceTypeCode = "xmlinput";
        EventSourceType eventSourceType = EventSourceType.builder().code(eventSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap=\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        String requestBody = "not really...";
        
        // setting the expectations for mocks
        when(mockedEventSourceTypeService.getEventSourceTypeByCode(eventSourceTypeCode)).thenReturn(eventSourceType);

        // call the method to be tested
        try {
            instance.process(eventSourceType, requestBody, uuid);
            fail("ReactionRuntimeException should have been thrown!");
        } catch(ReactionRuntimeException e) {
            assertEquals("Error occured when unmarhalling the request to XML!", e.getMessage());
        }
        verifyZeroInteractions(mockedEventMachineService);
    }

    
    @Test
    public void testProcess_unsuccessful_xml_moreMatchingEventSources() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String eventSourceTypeCode = "xmlinput";
        EventSourceType eventSourceType = EventSourceType.builder().code(eventSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap=\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        List<EventSource> eventSources = new ArrayList<>();
        eventSources.add(EventSource.builder().id(0l)
                                  .identifiers("{\"logfile\": \"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log\", \"host\": \"localhost\"}").build());
        eventSources.add(EventSource.builder().id(0l)
                                  .identifiers("{\"logfile\": \"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log\", \"host\": \"localhost\"}").build());
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedEventSourceTypeService.getEventSourceTypeByCode(eventSourceTypeCode)).thenReturn(eventSourceType);
        when(mockedEventSourceService.getEventSourceByEventSourceType(eventSourceType)).thenReturn(eventSources);

        // call the method to be tested
        try {
            instance.process(eventSourceType, requestBody, uuid);
            fail("ReactionConfigurationException should have been thrown!");
        } catch(ReactionConfigurationException e) {
            assertEquals(String.format("More than one lowest level event sources are found but only one is expected!"), e.getMessage());
        }
        verifyZeroInteractions(mockedEventMachineService);
    }

    
    @Test
    public void testProcess_unsuccessful_xml_noMatchingEventSource() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String eventSourceTypeCode = "xmlinput";
        EventSourceType eventSourceType = EventSourceType.builder().code(eventSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap=\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        List<EventSource> eventSources = new ArrayList<>();
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedEventSourceTypeService.getEventSourceTypeByCode(eventSourceTypeCode)).thenReturn(eventSourceType);
        when(mockedEventSourceService.getEventSourceByEventSourceType(eventSourceType)).thenReturn(eventSources);

        // call the method to be tested
        try {
            instance.process(eventSourceType, requestBody, uuid);
            fail("ReactionRuntimeException should have been thrown!");
        } catch(ReactionRuntimeException e) {
            assertEquals(String.format("No event source could be found for the specific event source type and the identifiers!"), e.getMessage());
        }
        verifyZeroInteractions(mockedEventMachineService);
    }

    
    @Test
    public void testProcess_unsuccessful_xml_noErrorDetector() throws IOException, XPathExpressionException, ReactionConfigurationException, ReactionExecutionFlowException {
        String uuid = "uuid";
        String eventSourceTypeCode = "xmlinput";
        EventSourceType eventSourceType = EventSourceType.builder().code(eventSourceTypeCode)
                                                                   .name("XML input")
                                                                   .pathToErrorMessage("/soap:Envelope/soap:Body/ns:request/ns:event/ns:message")
                                                                   .pathToIdentifiers("[{\"name\": \"host\",\"desc\": \"Host\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:host\"},{\"name\": \"logfile\",\"desc\": \"Log file\",\"path\": \"/soap:Envelope/soap:Body/ns:request/ns:event/ns:source\"}]")
                                                                   .namespaces("soap=\"http://schemas.xmlsoap.org/soap/envelope/\"\nns=\"http://acme.com/ns\"")
                                                                   .dataType(DataTypeEnum.XML).build();
        List<EventSource> eventSources = Collections.singletonList(EventSource.builder().id(0l)
                                                                      .identifiers("{\"logfile\": \"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log\", \"host\": \"localhost\"}").build());
        String requestBody = readFile("integrationTest/otherInput/xmlinput-req.xml");
        
        // setting the expectations for mocks
        when(mockedEventSourceTypeService.getEventSourceTypeByCode(eventSourceTypeCode)).thenReturn(eventSourceType);
        when(mockedEventSourceService.getEventSourceByEventSourceType(eventSourceType)).thenReturn(eventSources);
        when(mockedErrorDetectorService.search(any(Event.class))).thenReturn(null);

        // call the method to be tested
        HttpStatus httpStatus = instance.process(eventSourceType, requestBody, uuid);
        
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
