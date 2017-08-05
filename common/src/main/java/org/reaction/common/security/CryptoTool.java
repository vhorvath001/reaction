package org.reaction.common.security;

import java.security.Key;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import org.reaction.common.contants.EncryptionTypeEnum;
import org.springframework.core.ParameterizedTypeReference;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;


public class CryptoTool {

	
	private EncryptionEnvironmentLoader encryptionEnvironmentLoader;

	
	public Object encrypt(byte[] raw) throws UnrecoverableKeyException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, KeyStoreException, NoSuchAlgorithmException, NoSuchPaddingException {
		return encrypt(raw, encryptionEnvironmentLoader.getEncryptionType());
	}
	
	public Object encrypt(byte[] raw, Integer encryptionTypeCode) throws UnrecoverableKeyException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, KeyStoreException, NoSuchAlgorithmException, NoSuchPaddingException {
		EncryptionTypeEnum encryptionType = encryptionTypeCode == null ? EncryptionTypeEnum.NONE : EncryptionTypeEnum.findByCode(encryptionTypeCode);
		return encrypt(raw, encryptionType);
	}

	public <T> T decrypt(Object encrypted, TypeReference<T> responseType) throws UnrecoverableKeyException, InvalidKeyException, KeyStoreException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, JsonParseException, JsonMappingException, IOException {
		return decrypt(encrypted, encryptionEnvironmentLoader.getEncryptionType(), responseType);
	}
	
	public <T> T decrypt(Object encrypted, Integer encryptionTypeCode, TypeReference<T> responseType) throws UnrecoverableKeyException, InvalidKeyException, KeyStoreException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, JsonParseException, JsonMappingException, IOException {
		EncryptionTypeEnum encryptionType = encryptionTypeCode == null ? EncryptionTypeEnum.NONE : EncryptionTypeEnum.findByCode(encryptionTypeCode);
		return decrypt(encrypted, encryptionType, responseType);
	}

	private byte[] encrypt(byte[] raw, EncryptionTypeEnum type) throws IllegalBlockSizeException, BadPaddingException, UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException {
		switch (type) {
			case NONE:
				return raw;
			case CERTIFICATE_BASED:
				// with clientTrustStore and "server" alias
				Key key = null;
				if (encryptionEnvironmentLoader.getTruststore().isCertificateEntry(encryptionEnvironmentLoader.getTruststoreAlias())) {
					Certificate cert = encryptionEnvironmentLoader.getTruststore().getCertificate(encryptionEnvironmentLoader.getTruststoreAlias());
					key = cert.getPublicKey();
				} else {
					key = encryptionEnvironmentLoader.getTruststore().getKey(encryptionEnvironmentLoader.getTruststoreAlias(), encryptionEnvironmentLoader.getTruststorePassword().toCharArray());
				}
		
				Cipher eCipher = Cipher.getInstance(encryptionEnvironmentLoader.getTransformation());
				eCipher.init(Cipher.ENCRYPT_MODE, key);
				return Base64.getEncoder().encode(eCipher.doFinal(raw));
			case CREDENTIAL_BASED:
				throw new RuntimeException("Not implemented yet...");
			default:
				throw new RuntimeException("Ok, I will be surprised if this exception is thrown like ever...");
		}			
	}

	
	private <T> T decrypt(Object encrypted, EncryptionTypeEnum type, TypeReference<T> responseType) throws UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException, JsonParseException, JsonMappingException, IOException {
		ObjectMapper objectMapper = new ObjectMapper();
		switch (type) {
			case NONE:
				return (T)encrypted;
			case CERTIFICATE_BASED:
				// getting the key
				Key key = encryptionEnvironmentLoader.getKeystore().getKey(encryptionEnvironmentLoader.getKeystoreAlias(), encryptionEnvironmentLoader.getKeystorePassword().toCharArray());
				// initializing the cipher
				Cipher cipher = Cipher.getInstance(encryptionEnvironmentLoader.getTransformation());
				cipher.init(Cipher.DECRYPT_MODE, key);
				// getting the json as string
				String jsonString = new String( cipher.doFinal(Base64.getDecoder().decode(encrypted.toString().getBytes())) );
				// converting the json string to java beans
				return objectMapper.readValue(jsonString, responseType);
			case CREDENTIAL_BASED:
				throw new RuntimeException("Not implemented yet...");
			default:
				throw new RuntimeException("Ok, I will be surprised if this exception is thrown like ever...");
		}
	}

	public void setEncryptionEnvironmentLoader(EncryptionEnvironmentLoader encryptionEnvironmentLoader) {
		this.encryptionEnvironmentLoader = encryptionEnvironmentLoader;
	}

	
}