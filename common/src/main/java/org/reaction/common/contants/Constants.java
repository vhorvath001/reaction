package org.reaction.common.contants;

import java.security.SecureRandom;
import java.text.DateFormat;
import java.text.SimpleDateFormat;

public class Constants {

	
	public static final String APPLICATION_CONTEXT_PATH = "applicationContext.xml";
	public static final String MAIL_FROM = "Reaction-admin@NOREPLY";
	public static final String SYSPROP_ENGINE_CONFIG_FILE = "reaction.engine.config.file";
	public static final String HTTP_HEADER_SECURITY_SETTING = "Reaction-Security-Encryption-Setting";
	public static final String HTTP_HEADER_SECURITY_KEY = "Reaction-Security-Encryption-Key";
	public static final String KEY_GENERATION_ALGORYTHM = "AES";
	public static final String KEY_GENERATION_TRANSFORMATION = "AES/CBC/PKCS5Padding";
//	public static final int KEY_GENERATION_SIZE = 128;
	public static final String HTTP_HEADER_SECURITY_IV = "Reaction-Security-Encryption-IV";
	public static final String HTTP_HEADER_SECURITY_KEY_SIZE = "Reaction-Security-Encryption-KeySize";
	public static final byte[] SECURITY_SALT = {
		    (byte)0xc7, (byte)0x73, (byte)0x21, (byte)0x8c,
		    (byte)0x7e, (byte)0xc8, (byte)0xee, (byte)0x99 };
	
	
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
