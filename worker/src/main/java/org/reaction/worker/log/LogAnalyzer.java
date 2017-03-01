package org.reaction.worker.log;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.reaction.common.domain.Systm;
import org.reaction.worker.constants.LogHeaderPatternTypeEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class LogAnalyzer {

	
	private static final String BRACKET_PATTERN = "\\[\\~[^\\[\\~\\]]*\\]";
	private static final Logger LOGGER = LoggerFactory.getLogger(LogAnalyzer.class);
	
	// -> SystemEntity
	private String logLevel = null;
	private LocalDateTime dateTime = null;
	private String component = null;
	private String errorCode = null;
	private String message = null;
	private String clazz = null;
	private List<String> unknown = null;
	
	private Systm systm = null;
	
	
	public boolean process(String line) {
		final String logHeaderPattern = systm.getLogHeaderPattern();
		// 1. check if the line contains the header
		// <23-Jun-2014 15:10:34 o'clock BST> <Error> <oracle.soa.adapter> <BEA-000000> <JCABinding=>  CaseDataBamUtil:LPCaseWorkflowTasksDO_BamAdapter [ writetoBAM_ptt::write
		// ...
		// >
		// <[~DATE:dd-MMM-yyyy HH:mm:ss] o'clock BST> <[~LOGLEVEL]> <[~COMPONENT]> <[~ERROR-CODE]> <[~MESSAGE]
		// 1.1. find a good enough candidate -> replace the [~...] to .* and match the new pattern
		//   I have to escape the reg expr special characters -> as I replace to .* (replaceAll(BRACKET_PATTERN, ".*")) so before the replace I will escape the . and * characters because in the escape method I wont escape the ' and *
		String logHeaderRegExpr = escapeSpecChars(logHeaderPattern
				.replaceAll("[\\.\\*]", "\\\\$0")
				.replaceAll(BRACKET_PATTERN, ".*")
				);
		LOGGER.debug("Processing the following line:\n\t{}\nThe reg expression of the header is '{}'.", line, logHeaderRegExpr);
		Pattern pattern = Pattern.compile( logHeaderRegExpr + ".*" );
		if (pattern.matcher(line).matches()) {
			LOGGER.debug("I have found the header in the line!");
			// 1.2 finding the markers in the pattern and extracting the values from the line 
			pattern = Pattern.compile(BRACKET_PATTERN);
			Matcher matcher = pattern.matcher(logHeaderPattern);
			// the characters that are in front of the current marker (e.g. DATE) in the logHeaderPattern
			String startingChars = null;
			// the characters that are after the current marker (e.g. DATE) in the logHeaderPattern
			String trailingChars = null;
			int startingInd = 0;
			int trailingInd = 0;
			// I collect starting character from l to get the current value (e.g. first '<', then '<23-Jun-2014 15:10:34 o'clock BST> <' and then ...)
			StringBuffer cumulated = new StringBuffer();
			boolean go = true;
			if (!matcher.find()) {
				go = false;
			}
			int numberOfMarkersInLogHeaderPattern = 0;
			Map<String, String> extractedValues = new HashMap<>();
			LOGGER.debug("go = {}", go);
			while (go) {
				// 1.2.1. find the info marker (e.g. [~LOGLEVEL]) in the logHeaderPattern and extract the characters that are before the marker in the pattern and the other characters that after it
				//     e.g. for DATE: starting chars : '<', trailing chars: ' o'clock BST> <'
				// finding the starting chars
				trailingInd = matcher.start();
				startingChars = logHeaderPattern.substring(startingInd, trailingInd);
				startingInd = matcher.end();
				// getting the key from logHeaderPattern (e.g. DATE)
				String key = logHeaderPattern.substring(trailingInd+2, startingInd-1);
				LOGGER.debug("trailingInd = '{}', startingChars = '{}', startingInd = '{}', key = '{}'", trailingInd, startingChars, startingInd, key);
				boolean likelyRealKey = false;
				for (LogHeaderPatternTypeEnum e : Arrays.asList(LogHeaderPatternTypeEnum.values())) {
					if (key.equals(e.name()) || key.startsWith(LogHeaderPatternTypeEnum.DATE.name()+":")) {
						likelyRealKey = true;
						break;
					}
				}
				LOGGER.debug("likelyRealKey = {}", likelyRealKey);
				if (likelyRealKey) {
					
					
					
					ok, szoval nem a lenti substr-vel kellene baszkolodni, hanem reg expr-rel
					
					azaz atforditani a log header pattern valodi reg exp-be és remélni, hogy megtalálom a értékeket..getClass().
					
					[0-9]{4}-[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2},[0-9]{3} [A-Za-z]*  \[[a-zA-Z ]*\] \([a-zA-Z\:\-0-9 ]*\).*
					2017-03-01 16:01:58,027 INFO  [stdout] (Hibernate Search: collectionsloader-3)         this_.DICT_ENTRY_ID as DICT9_27_0_
					
					See the main method!
					
					
					
					// finding the trailing chars
					if (matcher.find()) {
						trailingInd = matcher.start();
					} else {
						trailingInd = logHeaderPattern.length();
						go = false;
					}
					trailingChars = logHeaderPattern.substring(startingInd, trailingInd);
					// with the starting and trailing chars find the value in the line and extract it
					cumulated.append(startingChars);
					LOGGER.debug("trailingInd = '{}', go = '{}', trailingChars = '{}', cumulated = '{}'", trailingInd, go, trailingChars, cumulated);
					String value = null;
					if (line.indexOf(cumulated.toString()) == 0) {
						int trailingIndinL = -1;
						if (trailingChars.length() == 0) {
							trailingIndinL = line.length();
						} else {
							trailingIndinL = line.indexOf(trailingChars, cumulated.length());
						}
						value = line.substring(cumulated.length(), trailingIndinL);
						cumulated.append(value);
						LOGGER.debug("value = '{}', cumulated = '{}'", value, cumulated);
					}
					// setting the value to a property of LogAnalyser
					extractedValues.put(key, value);
					numberOfMarkersInLogHeaderPattern++;
					LOGGER.debug("numberOfMarkersInLogHeaderPattern = '{}', extractedValues = '{}'", numberOfMarkersInLogHeaderPattern, extractedValues);
				}
			}
			
			// setting the value to a property of LogAnalyser if the extractedValues contains all the keys that defined in logHeaderPattern
			if (numberOfMarkersInLogHeaderPattern == extractedValues.keySet().size()) {
				extractedValues.keySet().stream().forEach(k -> setValue(k, extractedValues.get(k)));
				LOGGER.debug("return true. extractedValues = '{}'", extractedValues);
				return true;
			} else {
				LOGGER.info("The line below is rejected as it doesn't contain the log header.\n  line: {}\n  log header:{}", line, logHeaderPattern);
			}
		}
		LOGGER.debug("return false");
		return false;
	}


	private void setValue(String key, String value) {
		if (key.equals(LogHeaderPatternTypeEnum.LOGLEVEL.name())) {
			this.logLevel = value;
		}
		else if (key.equals(LogHeaderPatternTypeEnum.COMPONENT.name())) {
			this.component = value;
		}
		else if (key.equals(LogHeaderPatternTypeEnum.ERRORCODE.name())) {
			this.errorCode = value;
		}
		else if (key.equals(LogHeaderPatternTypeEnum.MESSAGE.name())) {
			this.message = value;
		}
		else if (key.equals(LogHeaderPatternTypeEnum.CLASS.name())) {
			this.clazz = value;
		}
		else if (key.equals(LogHeaderPatternTypeEnum.UNKNOWN.name())) {
		}
		else if (key.startsWith(LogHeaderPatternTypeEnum.DATE.name() + ":")) {
			// getting the date format and parse the date
			// 'DATE:dd-MMM-yyyy HH:mm:ss'
			String dateFormatText = key.replace(LogHeaderPatternTypeEnum.DATE.name() + ":", "");
			try {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormatText);
				dateTime = LocalDateTime.parse(value, formatter);
			} catch(IllegalArgumentException iae) {
				LOGGER.warn("The dateformate string ({}) in DATE is not valid! The value won't be taken into account.", dateFormatText);
				LOGGER.warn("The exception is", iae);
			} catch(DateTimeParseException dtpe) {
				LOGGER.warn("The value ({}) cannot be parsed to date! The value won't be taken into account.", value);
				LOGGER.warn("The exception is", dtpe);
			}
		}
	}


	private String escapeSpecChars(String pattern) {
		String escaped = pattern.replaceAll("[\\<\\(\\[\\{\\^\\-\\=\\$\\!\\|\\]\\}\\)‌​\\?\\+\\>]", "\\\\$0");
		return escaped;
	}
	
	
	public String getLogLevel() {
		return logLevel;
	}

	public String getComponent() {
		return component;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public String getMessage() {
		return message;
	}

	public String getClazz() {
		return clazz;
	}

	public List<String> getUnknown() {
		return unknown;
	}
	
	public LocalDateTime getDateTime() {
		return dateTime;
	}


	public void setSystm(Systm systm) {
		this.systm = systm;
	}


//	public static void main(String[] args) {
//		String line = "<23-Jun-2014 15:10:34 o'clock BST> 1<Error> 2<oracle.soa.adapter> 3<BEA-000000> 4<JCABinding=>  CaseDataBamUtil:LPCaseWorkflowTasksDO_BamAdapter [ writetoBAM_ptt::write";
//		
//		String logHeaderPattern = "<[~DATE:dd-MMM-yyyy HH:mm:ss] o'clock BST> 1<[~LOGLEVEL]> 2<[~COMPONENT]> 3<[~ERROR-CODE]> 4<[~MESSAGE]";
//		Systm systm = new Systm(null, null, null, null, logHeaderPattern, null, null, null, null);
//
//		LogAnalyzer logAnalyzer = new LogAnalyzer(systm);
//		logAnalyzer.process(line);
//	}
	

	public static void main(String[] args) {

//		String time = "14:35:59.99";
//		String timeRegex = "([01][0-9]|2[0-3]):([0-5][0-9]):([0-5][0-9])(?:\\.([0-9]{1,3}))?";
//		Pattern pattern = Pattern.compile(timeRegex);
//		Matcher matcher = pattern.matcher(time);
//		if (matcher.matches()) {
//		    String hours = matcher.group(1);
//		    String minutes = matcher.group(2);
//		    String seconds = matcher.group(3);
//		    String miliSeconds = matcher.group(4);
//		    System.out.println(hours + ", " + minutes  + ", " + seconds + ", " + miliSeconds);
//		}
		
		String reg = "([0-9]{4}-[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2},[0-9]{3}) ([A-Za-z]*)  \\[([a-zA-Z ]*)\\] \\(([a-zA-Z\\:\\-0-9 ]*)\\).*";
		String line = "2017-03-01 16:01:58,027 INFO  [stdout] (Hibernate Search: collectionsloader-3)         this_.DICT_ENTRY_ID as DICT9_27_0_";
		Pattern pattern = Pattern.compile( reg );
		Matcher matcher = pattern.matcher(line);
		if (matcher.find()) {
			System.out.println(matcher.group(1));
			System.out.println(matcher.group(2));
			System.out.println(matcher.group(3));
			System.out.println(matcher.group(4));
		} else {
			System.out.println("no finding");
		}
	}
}
