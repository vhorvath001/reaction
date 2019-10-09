package org.reaction.engine.notification.message;

import java.util.Calendar;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

// https://docs.splunk.com/Documentation/Splunk/6.3.0/Alert/Webhooks
// http://dev.splunk.com/view/dev-guide/SP-CAAAE7A
/*
{
    "result": {
        "user": "nick",
        "client_ip": "10.4.0.28",
        "status": "failure",
        "reason": "user-initiated"
    },
    "sid": "scheduler__admin__search__W2_at_1427942640_178",
    "results_link": "http:// splunk.local:8000/app/search/@go?sid=scheduler__admin__search__W2_at_1427942640_178",
    "search_name": Failed_Login_Attempts,
    "owner": "admin",
    "app": "search"
}

{  
   "result":{  
      "timestartpos":"0",
      "timeendpos":"24",
      "_kv":"1",
      "date_zone":"local",
      "linecount":"",
      "_serial":"1",
      "eventtype":"",
      "date_year":"2019",
      "_eventtype_color":"",
      "_raw":"2019-07-25 15:25:40.393 ERROR [org.reaction.engine.ReactionApplication:53]  - Error occured while stopping the application context! \njava.lang.NullPointerException: null\n\tat org.reaction.engine.ReactionApplication.stop(ReactionApplication.java:51)\n\tat org.reaction.engine.ReactionApplication.lambda$main$0(ReactionApplication.java:29)\n\tat java.lang.Thread.run(Thread.java:748)",
      "_si":[  
         "localhost.localdomain",
         "main"
      ],
      "_time":"1564064740.393",
      "_confstr":"source::/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log|host::localhost.localdomain|reaction-engine",
      "_sourcetype":"reaction-engine",
      "date_month":"july",
      "host":"localhost.localdomain",
      "_indextime":"1564064743",
      "date_mday":"25",
      "sourcetype":"reaction-engine",
      "splunk_server":"localhost.localdomain",
      "index":"main",
      "punct":"--_::.__[...:]__-_______!_..:_t_....(.:)t_....$$(.",
      "_subsecond":".393",
      "date_second":"40",
      "date_wday":"thursday",
      "date_minute":"25",
      "date_hour":"15",
      "source":"/home/vikhor/work/reaction/tmp/reaction-engine-standalone-1.1/logs/reaction-engine.log"
   },
   "results_link":"http://localhost.localdomain:8000/app/reaction-engine-standalone/search?q=%7Cloadjob%20rt_scheduler__dataadmin_cmVhY3Rpb24tZW5naW5lLXN0YW5kYWxvbmU__RMD57dfd28f7a7d7744e_at_1564064699_3.0%20%7C%20head%202%20%7C%20tail%201&earliest=0&latest=now",
   "app":"reaction-engine-standalone",
   "search_name":"Alert - NullPointerException",
   "sid":"rt_scheduler__dataadmin_cmVhY3Rpb24tZW5naW5lLXN0YW5kYWxvbmU__RMD57dfd28f7a7d7744e_at_1564064699_3.0",
   "owner":"dataadmin"
}

1. create an app in Splunk
2. create the alert
3. move the alert to the app created in step 1
4. create a system with type SPLUNK in Reaction and its name has to be equal to the name of the app created in step 1
 */
@Data
public class SplunkMessage implements NotificationMessage {
	
	
	private static String RESULT_TIME = "_time";
	private static String RESULT_RAW = "_raw";
	private static final Logger LOGGER = LoggerFactory.getLogger(SplunkMessage.class);
	
	
	//  the contents of the "result" key will always vary, depending on the search that is triggering the alert action
	private Map<String, ?> result;
	private String sid;
	@JsonProperty("results_link")
	private String resultsLink;
	@JsonProperty("search_name")
	private String searchName;
	private String owner;
	private String app;

	
	public Calendar getDate() {
		Calendar c = null;
		try {
			if (result.get(RESULT_TIME) != null) {
				c = Calendar.getInstance();
		        c.setTimeInMillis(Double.valueOf( (String)result.get(RESULT_TIME) ).longValue());
			}
		} catch(NumberFormatException nfe) {
			LOGGER.error("The value '"+ result.get(RESULT_TIME) + "' in Splunk message cannot be converted to long!", nfe);
		}
		return c;
	}


	public String getMessage() {
		try {
			return (String) result.get(RESULT_RAW);
		} catch(ClassCastException cce) {
			LOGGER.error("The value '"+ result.get(RESULT_RAW) + "' in Splunk message cannot be converted to string!", cce);
			return null;
		}
	}


    @Override
    public String getUuid() {
        return sid;
    }

}
