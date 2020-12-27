package org.reaction.engine.service;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import org.reaction.common.contants.DataTypeEnum;
import org.reaction.common.contants.EventInitiatorEnum;
import org.reaction.common.domain.ErrorDetector;
import org.reaction.common.domain.Event;
import org.reaction.common.domain.InputSourceType;
import org.reaction.common.domain.Systm;
import org.reaction.common.exception.ReactionConfigurationException;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.engine.persistence.service.ErrorDetectorService;
import org.reaction.engine.persistence.service.SystmService;
import org.reaction.engine.service.utils.ExternalInputData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;
import org.springframework.util.StringUtils;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.transaction.Transactional;
import javax.xml.namespace.NamespaceContext;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.StringReader;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class DefaultEventProcessingService implements EventProcessingService {

	
	private static final Logger LOGGER = LoggerFactory.getLogger(DefaultEventProcessingService.class);
	
	@Autowired
	private ObjectMapper objectMapper;
	@Autowired
	private EventMachineService eventMachineService;
	@Autowired
	private SystmService systmService;
	@Autowired
	private ErrorDetectorService errorDetectorService;
	// for H2 management console UI -> debug - expressions : org.h2.tools.Server.startWebServer(((javax.sql.DataSource)context.getBean("dataSource")).getConnection())
//	@Autowired
//	private ApplicationContext context;
	
	
	@Override
	@Transactional
	public HttpStatus process(InputSourceType inputSourceType, String requestBody, String uuid) throws XPathExpressionException, JsonParseException, JsonMappingException, IOException, ReactionConfigurationException, ReactionExecutionFlowException {
		LOGGER.info("An event candidate has arrived. input source type ={}", inputSourceType);
		LOGGER.debug("Request body = {}", requestBody);
		// get namespace map
		Map<String,String> namespaces = getNamespaces(inputSourceType.getNamespaces(), inputSourceType.getDataType());
		// unmarshalling the payload text to JSON or to XML
		Object payload = unmarshall(inputSourceType.getDataType(), requestBody);
		// extracting the information from payload
		ExternalInputData externalInputData = craftExternalInputData(payload, inputSourceType, namespaces);
		// getting the system by the extracted info and the input source type
		Systm systm = getSystem(externalInputData, inputSourceType);
		// creating the event
		Event event = craftEvent(systm, uuid, externalInputData);
		// looking for a matching error detector
		ErrorDetector errorDetector = errorDetectorService.search(event);
		// process the event if error detector is found
		if (errorDetector != null) {
			LOGGER.debug("I have found the following ErrorDetector for the event: \n{}", errorDetector);
			
			event.setErrorDetector(errorDetector);
			event.setExecutionFlow(errorDetector.getExecutionFlow());
			eventMachineService.processEvent(event);
			return HttpStatus.CREATED;
		} else {
			LOGGER.warn("No ErrorDetector record belongs to arrived event => it cannot be processed, it is ignored.");
			return HttpStatus.OK;
		}
	}


	@Override
	public List<String> checkIdentifiers(String message, List<String> identifiers, String dataTypeString, String namespacesString) throws ReactionConfigurationException {
		List<String> values = new ArrayList<>();
		DataTypeEnum dataType = DataTypeEnum.valueOf(dataTypeString);
		String payloadText = decodeBase64(message);
		LOGGER.trace("payloadText: {}", payloadText);
		Object payload = unmarshall(dataType, payloadText);
		Map<String,String> namespaces = getNamespaces(namespacesString, dataType);
		for(String identifier : identifiers) {
			try {
				values.add(extract(payload, identifier, dataType, namespaces));
			} catch(Exception e) {
				values.add(e.getMessage());
			}
			LOGGER.trace("value: {}", values.get(values.size()-1));
		}
		return values;
	}

	private String decodeBase64(String message) {
		try {
			return new String(Base64Utils.decodeFromString(message));
		} catch(Exception e) {
			throw new ReactionRuntimeException("Exception occurred when Base64 decoding the message!");
		}
	}


	private Event craftEvent(Systm systm, String uuid, ExternalInputData externalInputData) {
		return Event.builder().systmId(systm.getId())
		                      .initiatedBy(EventInitiatorEnum.BY_EXTERNAL_SOURCE)
		                      .identifier(uuid)
		                      .message(externalInputData.getErrorMessage()).build();
	}


	private Systm getSystem(ExternalInputData externalInputData, InputSourceType inputSourceType) throws ReactionConfigurationException {
		List<Systm> foundSystms = new ArrayList<>();
		// first get the systems that has the input source type
		List<Systm> systms = systmService.getSystmByInputSourceType(inputSourceType);
		// looping through these systems and check which one has the same values as in externalInputData
		for(Systm systm : systms) {
			try {
				Map<String,String> identifiers = objectMapper.readValue(systm.getIdentifiers(), new TypeReference<Map<String,String>>() {});
				LOGGER.debug("externalInputData.identifiers: {}   ?==   identifiers: {}", externalInputData.getIdentifiers(), identifiers);
				if (externalInputData.getIdentifiers().equals(identifiers)) {
					foundSystms.add(systm);
				}
			} catch(IOException|NullPointerException e) {
				LOGGER.error("Error occurred when trying the parse the 'identifiers' in the following System: {}", systm);
				throw new ReactionConfigurationException("Error occured when reading the JSON text from Systm.identifiers!", e);
			}
		}
		if (foundSystms.size() == 0) {
            LOGGER.error("No system could be found for the input source type '{}'. The identifiers are {}.", inputSourceType.getName(), externalInputData.getIdentifiers());
            throw new ReactionRuntimeException("No system could be found for the specific input source type and the identifiers!");
		} else if (foundSystms.size() == 1) {
			LOGGER.debug("The found system is {}.", foundSystms.get(0));
			return foundSystms.get(0);
		} else {
			LOGGER.error("More than lowest level system are found but only one is expected! The found systems are {}", foundSystms.stream().map(s -> s.toString()).collect(Collectors.joining(", ")));
			throw new ReactionConfigurationException("More than one lowest level system are found but only one is expected!");
		}
	}


	private Map<String,String> getNamespaces(String namespacesString, DataTypeEnum dataType) throws ReactionConfigurationException {
		if (!dataType.equals(DataTypeEnum.XML)) {
			return null;
		}
		Map<String,String> namespaces = new HashMap<>();
		if (namespacesString != null) {
			for(String _line : namespacesString.split("\\r?\\n")) {
				String line = _line.replace("\"", "");
				if (!line.contains("=")) {
				    LOGGER.error(String.format("The following namespace doesn't contain an equal sign! {}", _line));
					throw new ReactionConfigurationException("The namespace text doesn't contain an equal sign!"); 
				}
				if (line.indexOf("=") == 0 || line.indexOf("=") == line.length()-1) {
                    LOGGER.error(String.format("The following namespace doesn't contain URI or key! {}", _line));
					throw new ReactionConfigurationException("The namespace text doesn't contains the URI or the key!"); 
				}
				namespaces.put(line.substring(0,line.indexOf("=")), line.substring(line.indexOf("=")+1));
			}
		}
		LOGGER.debug("The namespaces that were extracted are {}", namespaces);
		return namespaces;
	}


	private ExternalInputData craftExternalInputData(Object payload, InputSourceType inputSourceType, Map<String, String> namespaces) throws XPathExpressionException, JsonParseException, JsonMappingException, IOException, ReactionConfigurationException {
		ExternalInputData externalInputData = new ExternalInputData();
		
		externalInputData.setErrorMessage(extract(payload, inputSourceType.getPathToErrorMessage(), inputSourceType.getDataType(), namespaces));
		
		List<Map<String,String>> identifiers = getIdentifiers(inputSourceType.getPathToIdentifiers());
		
		for(Map<String,String> identifier : identifiers) {
		    if (StringUtils.isEmpty(identifier.get("name")) || StringUtils.isEmpty(identifier.get("path"))) {
                LOGGER.error("The 'name' or 'path' cannot be found in the 'pathToIdentifiers' in the following InputSourceType: {}", inputSourceType);
                throw new ReactionConfigurationException("The 'name' or 'path' cannot be found in the 'pathToIdentifiers' in the InputSourceType!");
		    }
			externalInputData.getIdentifiers().put(identifier.get("name"),
					                               extract(payload, identifier.get("path"), inputSourceType.getDataType(), namespaces));
			
		}
		LOGGER.debug("externalInputData: {}", externalInputData);
		return externalInputData;
	}

	
	private List<Map<String, String>> getIdentifiers(String pathToIdentifiers) throws JsonParseException, JsonMappingException, IOException, ReactionConfigurationException {
		if (StringUtils.isEmpty(pathToIdentifiers)) {
			throw new ReactionConfigurationException("The PATH_TO_IDENTIFIERS is empty!");
		}
		return objectMapper.readValue(pathToIdentifiers, new TypeReference<List<Map<String,String>>>(){});
	}


	private String extract(Object payload, String path, DataTypeEnum dataType, Map<String,String> namespaces) throws XPathExpressionException {
		LOGGER.debug("Extracting the path '{}' from the {} object with the namespaces {}.", path, dataType, namespaces);
		String value = null;
		switch(dataType) {
			case JSON:
				value = ((DocumentContext)payload).read(path);
				break;
			case XML:
				XPath xPath = XPathFactory.newInstance().newXPath();
				xPath.setNamespaceContext(
					new NamespaceContext() {
						@Override
						public Iterator<String> getPrefixes(String arg0) {
							return null;
						}
						@Override
						public String getPrefix(String arg0) {
							return null;
						}						
						@Override
						public String getNamespaceURI(String key) {
							return namespaces.get(key);
						}
				    });
				value = (String) xPath.compile(path).evaluate((Document)payload, XPathConstants.STRING);
				break;
		}
		LOGGER.debug("The extracted value is {}.", value);
		return value;
	}


	private Object unmarshall(DataTypeEnum dataType, String requestBody) {
		switch(dataType) {
			case JSON:
				return JsonPath.parse(requestBody);
			case XML:
				try {
					InputSource source = new InputSource(new StringReader(requestBody));
	
					DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
					documentBuilderFactory.setNamespaceAware(true);
					DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
					return documentBuilder.parse(source);
				} catch(IOException|ParserConfigurationException|SAXException e) {
					throw new ReactionRuntimeException("Error occured when unmarhalling the request to XML!", e);
				}
			default:
				throw new ReactionRuntimeException(String.format("Unknown data type '%s'!", dataType));
		}
	}

}
