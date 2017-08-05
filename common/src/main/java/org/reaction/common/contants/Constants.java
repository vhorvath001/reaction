package org.reaction.common.contants;

import java.text.DateFormat;
import java.text.SimpleDateFormat;

public class Constants {

	
	public static final String APPLICATION_CONTEXT_PATH = "applicationContext.xml";
	public static final String MAIL_FROM = "Reaction-admin@NOREPLY";
	public static final String SYSPROP_ENGINE_CONFIG_FILE = "reaction.engine.config.file";
	public static final String HTTP_HEADER_SECURITY_SETTING = "Reaction-Security-Encryption-Setting";
	
	private static final ThreadLocal<DateFormat> localDateFormat = new ThreadLocal<DateFormat>() {
		@Override
		protected DateFormat initialValue() {
			return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		}
	};
	public static DateFormat getDateFormat() {
		return localDateFormat.get();
	}
}
