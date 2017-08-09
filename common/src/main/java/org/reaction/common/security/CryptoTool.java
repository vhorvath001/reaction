package org.reaction.common.security;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.util.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import org.reaction.common.contants.EncryptionTypeEnum;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;


public class CryptoTool {

	
	private EncryptionEnvironmentLoader encryptionEnvironmentLoader;

	
	public byte[] encrypt(byte[] raw) throws UnrecoverableKeyException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, KeyStoreException, NoSuchAlgorithmException, NoSuchPaddingException {
		return encrypt(raw, encryptionEnvironmentLoader.getEncryptionType());
	}
	
	public byte[] encrypt(byte[] raw, EncryptionTypeEnum type) throws IllegalBlockSizeException, BadPaddingException, UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException {
		if (raw.length == 0) {
			return raw;
		}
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

	public <T> T decrypt(String encrypted, TypeReference<T> responseType) throws UnrecoverableKeyException, InvalidKeyException, KeyStoreException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, JsonParseException, JsonMappingException, IOException {
		// getting the byte array and convert them to String
		byte[] decryptedAsBytes = decrypt(encrypted, encryptionEnvironmentLoader.getEncryptionType());
		String jsonString = new String( decryptedAsBytes, "UTF-8" );
		// converting the json string to java beans
		return new ObjectMapper().readValue(jsonString, responseType);
	}
	
	public byte[] decrypt(String encrypted, EncryptionTypeEnum encryptionType) throws UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException, JsonParseException, JsonMappingException, IOException {
		if (encrypted == null || encrypted.isEmpty()) {
			return new byte[0];
		}
		switch (encryptionType) {
			// if NONE then the decrypt is not called
//			case NONE:
			case CERTIFICATE_BASED:
				// getting the key
				Key key = encryptionEnvironmentLoader.getKeystore().getKey(encryptionEnvironmentLoader.getKeystoreAlias(), encryptionEnvironmentLoader.getKeystorePassword().toCharArray());
				// initializing the cipher
				Cipher cipher = Cipher.getInstance(encryptionEnvironmentLoader.getTransformation());
				cipher.init(Cipher.DECRYPT_MODE, key);
				// getting the json as string
				return cipher.doFinal(Base64.getDecoder().decode(encrypted.toString().getBytes()));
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