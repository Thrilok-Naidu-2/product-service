package com.marksandspencer.extractor.configuration;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;

import javax.net.ssl.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.*;
import java.security.cert.CertificateException;
import java.util.Arrays;

public class SSLContextCustomizer {

    private static SSLContextCustomizer sslContextCustomizer;

    public static SSLContextCustomizer getInstance() {
        if (sslContextCustomizer == null) {
            sslContextCustomizer = new SSLContextCustomizer();
        }
        return sslContextCustomizer;
    }


    public SSLContext getcustomizedSSLContext() throws KeyManagementException, UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException, IOException, CertificateException {
        String jksFilePath = System.getenv("JAVAX_NET_SSL_JKS_PATH") == null ? System.getProperty("JAVAX_NET_SSL_JKS_PATH") : System.getenv("JAVAX_NET_SSL_JKS_PATH");
        char[] password = (System.getenv("JAVAX_NET_SSL_JKS_PASSWORD") == null ? System.getProperty("JAVAX_NET_SSL_JKS_PASSWORD") : System.getenv("JAVAX_NET_SSL_JKS_PASSWORD")).toCharArray();
        KeyStore customKeyStore = null;
        try (InputStream cert = new FileInputStream(jksFilePath)) {
            customKeyStore = KeyStore.getInstance("jks");
            customKeyStore.load(cert, password);
        }

        String defaultAlgorithm = KeyManagerFactory.getDefaultAlgorithm();
        X509KeyManager customKeyManager = getKeyManager("SunX509", customKeyStore, password);
        X509KeyManager jvmKeyManager = getKeyManager(defaultAlgorithm, null, null);
        X509TrustManager customTrustManager = getTrustManager("SunX509", customKeyStore);
        X509TrustManager jvmTrustManager = getTrustManager(defaultAlgorithm, null);

        KeyManager[] keyManagers = { new CompositeX509KeyManager(ImmutableList.of(customKeyManager, jvmKeyManager)) };
        TrustManager[] trustManagers = { new CompositeX509TrustManager(ImmutableList.of(customTrustManager, jvmTrustManager)) };


        SSLContext contextTlsv12 = SSLContext.getInstance("TLSv1.2");
        contextTlsv12.init(keyManagers, trustManagers, null);
        SSLContext.setDefault(contextTlsv12);
        return contextTlsv12;
    }

    private X509KeyManager getKeyManager(String algorithm, KeyStore keystore, char[] password) throws UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException {
        KeyManagerFactory factory = KeyManagerFactory.getInstance(algorithm);
        factory.init(keystore, password);
        return Iterables.getFirst(Iterables.filter(
                Arrays.asList(factory.getKeyManagers()), X509KeyManager.class), null);
    }

    private X509TrustManager getTrustManager(String algorithm, KeyStore keystore) throws NoSuchAlgorithmException, KeyStoreException {
        TrustManagerFactory factory = TrustManagerFactory.getInstance(algorithm);
        factory.init(keystore);
        return Iterables.getFirst(Iterables.filter(
                Arrays.asList(factory.getTrustManagers()), X509TrustManager.class), null);
    }

}
