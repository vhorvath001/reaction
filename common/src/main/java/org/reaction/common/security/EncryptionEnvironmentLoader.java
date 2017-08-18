package org.reaction.common.security;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;

import javax.annotation.PostConstruct;

import org.reaction.common.contants.EncryptionTypeEnum;

public class EncryptionEnvironmentLoader {

	private String keystoreLocation;
	private String keystorePassword;
	private String keystoreType;
	private String keystoreAlias;
	
	private String truststoreLocation;
	private String truststorePassword;
	private String truststoreType;
	private String truststoreAlias;
	
	private String transformation;
	private EncryptionTypeEnum encryptionType;
	
	private KeyStore keystore;
	private KeyStore truststore;

	@PostConstruct
	public void load() throws KeyStoreException, NoSuchAlgorithmException, CertificateException, IOException {
		if (keystoreType.isEmpty() || keystoreLocation.isEmpty() || keystorePassword.isEmpty() || truststoreType.isEmpty() || truststoreLocation.isEmpty() || truststorePassword.isEmpty()) {
			return;
		}
			
		// loading the keystore
		keystore = KeyStore.getInstance(keystoreType);
		FileInputStream streamKs = new FileInputStream(keystoreLocation);
		keystore.load(streamKs, keystorePassword.toCharArray());

		// loading the truststore
		truststore = KeyStore.getInstance(truststoreType);
		FileInputStream streamTs = new FileInputStream(truststoreLocation);
		truststore.load(streamTs, truststorePassword.toCharArray());
	}

	public KeyStore getKeystore() {
		return keystore;
	}

	public KeyStore getTruststore() {
		return truststore;
	}

	public void setKeystoreLocation(String keystoreLocation) {
		this.keystoreLocation = keystoreLocation;
	}

	public void setKeystorePassword(String keystorePassword) {
		this.keystorePassword = keystorePassword;
	}

	public void setKeystoreType(String keystoreType) {
		this.keystoreType = keystoreType;
	}

	public void setTruststoreLocation(String truststoreLocation) {
		this.truststoreLocation = truststoreLocation;
	}

	public void setTruststorePassword(String truststorePassword) {
		this.truststorePassword = truststorePassword;
	}

	public void setTruststoreType(String truststoreType) {
		this.truststoreType = truststoreType;
	}

	public String getKeystoreAlias() {
		return keystoreAlias;
	}

	public void setKeystoreAlias(String keystoreAlias) {
		this.keystoreAlias = keystoreAlias;
	}

	public String getTruststoreAlias() {
		return truststoreAlias;
	}

	public void setTruststoreAlias(String truststoreAlias) {
		this.truststoreAlias = truststoreAlias;
	}

	public String getKeystorePassword() {
		return keystorePassword;
	}

	public String getTruststorePassword() {
		return truststorePassword;
	}

	public String getTransformation() {
		return transformation;
	}

	public void setTransformation(String transformation) {
		this.transformation = transformation;
	}

	public EncryptionTypeEnum getEncryptionType() {
		return encryptionType;
	}

	public void setEncryptionType(String encryptionType) {
		this.encryptionType = EncryptionTypeEnum.valueOf(encryptionType);
	}

}
