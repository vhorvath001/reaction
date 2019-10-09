package org.reaction.worker.call;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.Map;

import org.apache.http.client.HttpClient;
import org.apache.http.conn.ssl.DefaultHostnameVerifier;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.PrivateKeyDetails;
import org.apache.http.ssl.PrivateKeyStrategy;
import org.apache.http.ssl.SSLContextBuilder;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.util.Assert;
import org.springframework.util.ResourceUtils;
import org.springframework.web.client.RestTemplate;

public class SSLRestTemplate extends RestTemplate {

    
//    static {
//        try {
//            System.out.println("---------" + ResourceUtils.getFile("file:/home/vikhor/work/reaction/tmp/worker/security/client_ssl.jks").getAbsolutePath());
//        System.setProperty("javax.net.debug", "all");
////        System.setProperty("jdk.tls.client.protocols", "TLSv1.2");
////        System.setProperty("https.protocols", "TLSv1.2");        
//        System.setProperty("javax.net.ssl.trustStore", ResourceUtils.getFile("file:/home/vikhor/work/reaction/tmp/worker/security/client_ssl.jks").getAbsolutePath());
//        System.setProperty("javax.net.ssl.trustStorePassword", "secret");
//        System.setProperty("javax.net.ssl.keyStore", ResourceUtils.getFile("file:/home/vikhor/work/reaction/tmp/worker/security/client_ssl.jks").getAbsolutePath());
//        System.setProperty("javax.net.ssl.keyStorePassword", "secret");
//        } catch(Exception e) {
//            System.out.println(e);
//        }
//    }

    public SSLRestTemplate(HttpComponentsClientHttpRequestFactory requestFactory, boolean sslEnable, boolean twoWaySSl, 
                           String locationKeyStore, String passwordKeyStore, String alias,
                           String locationTrustStore, String passwordTrustStore, boolean enableHostnameVerifier) throws KeyStoreException, NoSuchAlgorithmException, CertificateException, IOException, KeyManagementException, UnrecoverableKeyException {
        super();
        
        System.out.println("sslEnable: " +sslEnable);
        System.out.println("twoWaySSl: "+twoWaySSl);
        System.out.println("locationKeyStore: "+locationKeyStore);
        System.out.println("passwordKeyStore: "+passwordKeyStore);
        System.out.println("alias: "+alias);
        System.out.println("locationTrustStore: "+locationTrustStore);
        System.out.println("passwordTrustStore: "+passwordTrustStore);
        System.out.println("enableHostnameVerifier: "+enableHostnameVerifier);
        
        if (sslEnable) {
            Assert.hasText(locationTrustStore, "The 'rest_call.ssl.truststore.location' must not be empty!");
            Assert.hasText(passwordTrustStore, "The 'rest_call.ssl.truststore.password' must not be empty!");
            if (twoWaySSl) {
                Assert.hasText(locationKeyStore, "The 'rest_call.ssl.keystore.location' must not be empty!");
                Assert.hasText(passwordKeyStore, "The 'rest_call.ssl.keystore.password' must not be empty!");
                Assert.hasText(alias, "The 'rest_call.ssl.keystore.alias' must not be empty!");
            }
    
//            System.setProperty("javax.net.debug", "all");
//    //        System.setProperty("jdk.tls.client.protocols", "TLSv1.2");
//    //        System.setProperty("https.protocols", "TLSv1.2");        
//            System.setProperty("javax.net.ssl.trustStore", ResourceUtils.getFile(locationKeyStore).getAbsolutePath());
//            System.setProperty("javax.net.ssl.trustStorePassword", passwordKeyStore);
//            System.setProperty("javax.net.ssl.keyStore", ResourceUtils.getFile(locationKeyStore).getAbsolutePath());
//            System.setProperty("javax.net.ssl.keyStorePassword", passwordKeyStore);
            
            // TODO close the inputstreams
            KeyStore keyStore = KeyStore.getInstance("jks");
            InputStream inputStream = new FileInputStream(ResourceUtils.getFile(locationKeyStore));
            keyStore.load(inputStream, passwordKeyStore.toCharArray());
            
            KeyStore trustStore = KeyStore.getInstance("jks");
            inputStream = new FileInputStream(ResourceUtils.getFile(locationTrustStore));
            trustStore.load(inputStream, passwordTrustStore.toCharArray());
            
            // TODO test with enableHostnameVerifier set to true
            SSLConnectionSocketFactory socketFactory = new SSLConnectionSocketFactory(new SSLContextBuilder().loadTrustMaterial(trustStore, new TrustSelfSignedStrategy())
                                                                                                             .loadKeyMaterial(keyStore, 
                                                                                                                              passwordKeyStore.toCharArray(),
                                                                                                                              (m, s) -> alias).build(),
                                                                                      enableHostnameVerifier ? new DefaultHostnameVerifier() : new NoopHostnameVerifier());
            
            HttpClient httpClient = HttpClients.custom().setSSLSocketFactory(socketFactory).build();
            requestFactory.setHttpClient(httpClient);
            
            this.setRequestFactory(requestFactory);
        }
    }

    
    
}
