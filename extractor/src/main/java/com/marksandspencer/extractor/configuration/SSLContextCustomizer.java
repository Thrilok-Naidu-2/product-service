package com.marksandspencer.extractor.configuration;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;

import javax.net.ssl.*;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.security.*;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.List;

public class SSLContextCustomizer {

    private static SSLContextCustomizer sslContextCustomizer;

    public static SSLContextCustomizer getInstance() {
        if (sslContextCustomizer == null) {
            sslContextCustomizer = new SSLContextCustomizer();
        }
        return sslContextCustomizer;
    }

    public void customize()  {
        try {
            X509TrustManager atlasMongoDbTrustManager = getAtlasMongoDbTrustManager();
            X509TrustManager ibmMqTrustManager = getIbmMqTrustManager();

            X509TrustManager mergedTrustManager = createMergedTrustManager(atlasMongoDbTrustManager, ibmMqTrustManager);
            setSystemTrustManager(mergedTrustManager);
            System.setProperty("javax.net.ssl.keyStorePassword", System.getenv("JAVAX_NET_SSL_KEYSTOREPASSWORD"));
            System.setProperty("javax.net.ssl.keyStore", System.getenv("JAVAX_NET_SSL_KEYSTORE_PATH"));
        } catch (NoSuchAlgorithmException | KeyManagementException | KeyStoreException | CertificateException | IOException e) {
            e.printStackTrace();
        }

    }

    private X509TrustManager getAtlasMongoDbTrustManager() throws NoSuchAlgorithmException, KeyStoreException {
        return findDefaultTrustManager(null);
    }

    private X509TrustManager getIbmMqTrustManager() throws FileNotFoundException, KeyStoreException, IOException,
            NoSuchAlgorithmException, CertificateException {
        try (InputStream cert = new FileInputStream(System.getenv("JAVAX_NET_SSL_TRUSTSTORE_PATH"))) {
            KeyStore myTrustStore = KeyStore.getInstance("jks");
            myTrustStore.load(cert, System.getenv("JAVAX_NET_SSL_TRUSTSTOREPASSWORD").toCharArray());
            return findDefaultTrustManager(myTrustStore);
        }
    }

    private X509TrustManager findDefaultTrustManager(KeyStore keyStore)
            throws NoSuchAlgorithmException, KeyStoreException {
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());

        tmf.init(keyStore);

        for (TrustManager tm : tmf.getTrustManagers()) {
            if (tm instanceof X509TrustManager) {
                return (X509TrustManager) tm;
            }
        }
        return null;
    }

    private X509TrustManager createMergedTrustManager(X509TrustManager jreTrustManager,
                                                      X509TrustManager customTrustManager) {
        return new X509TrustManager() {
            @Override
            public X509Certificate[] getAcceptedIssuers() {
                List<X509Certificate> certificates = Arrays.asList(jreTrustManager.getAcceptedIssuers());
                certificates.addAll(Arrays.asList(customTrustManager.getAcceptedIssuers()));
                return (X509Certificate[]) certificates.toArray();
            }

            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                try {
                    jreTrustManager.checkServerTrusted(chain, authType);
                } catch (CertificateException e) {
                    customTrustManager.checkServerTrusted(chain, authType);
                }
            }

            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                try {
                    jreTrustManager.checkClientTrusted(chain, authType);
                } catch (CertificateException e) {
                    customTrustManager.checkClientTrusted(chain, authType);
                }
            }

        };
    }

    private void setSystemTrustManager(X509TrustManager mergedTrustManager)
            throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext sslContext = SSLContext.getInstance(System.getProperty("spring.data.mongodb.tls.version", "TLSv1.2"));
        sslContext.init(null, new TrustManager[] { mergedTrustManager }, null);

        SSLContext.setDefault(sslContext);
    }


    public void customise() throws KeyManagementException, UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException, IOException, CertificateException {
        String jksFilePath = System.getenv("JAVAX_NET_SSL_JKS_PATH");
        char[] password = System.getenv("JAVAX_NET_SSL_JKS_PASSWORD").toCharArray();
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

        KeyManager[] keyManagers = { new CompositeX509KeyManager(ImmutableList.of(jvmKeyManager, customKeyManager)) };
        TrustManager[] trustManagers = { new CompositeX509TrustManager(ImmutableList.of(jvmTrustManager, customTrustManager)) };

        SSLContext context = SSLContext.getInstance("TLSv1.2");
        context.init(keyManagers, trustManagers, null);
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
