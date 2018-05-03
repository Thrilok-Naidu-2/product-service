package com.marksandspencer.stack.configuration;

import com.ibm.mq.jms.MQConnectionFactory;
import com.ibm.msg.client.wmq.WMQConstants;
import com.marksandspencer.stack.helper.HttpUtils;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLContexts;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.hibernate.validator.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jms.core.JmsTemplate;

import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.net.ssl.SSLContext;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.security.KeyStore;

@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "product")
public class ApplicationConfig {

	private static final String FILENAME_KEYSTORE = "productservice_keystore.jks";

	@Value("${keystore.password}")
	private String keystorePasswd;

	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.packCollectionName}")
	private String packCollectionName;

	@Value("${mq.broker1}")
	private String defaultBrokerUrl1;

	@Value("${mq.broker1}")
	private String defaultBrokerUrl2;

	@Value("${mq.queueManager1}")
	private String mqQueueManager1;

	@Value("${mq.queueManager2}")
	private String mqQueueManager2;

	@Value("${mq.queue}")
	private String mqQueue;

	@Value("${mq.channel}")
	private String mqChannel;

	@Value("${mq.port}")
	private int mqPort;

	@NotNull
	private String endpoint;

	@NotBlank
	private String apiKey;

	@NotNull
	private String packendpoint;

	public void setEndpoint(final String endpoint) {
		this.endpoint = endpoint;
	}

	public URI getEndpoint() {
		return URI.create(endpoint);
	}

	public void setApiKey(final String key) {
		this.apiKey = key;
	}

	public String getApiKey() {
		return apiKey;
	}

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	public String getPackCollectionName() {
		return packCollectionName;
	}

	public void setPackCollectionName(String packCollectionName) {
		this.packCollectionName = packCollectionName;
	}

	public String getPackendpoint() {
		return packendpoint;
	}

	public void setPackendpoint(String packendpoint) {
		this.packendpoint = packendpoint;
	}

	@Bean("ConnectionFactory1")
	@Primary
	public ConnectionFactory connectionFactory1() throws JMSException {
		final MQConnectionFactory connectionFactory = new MQConnectionFactory();
		connectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
		connectionFactory.setHostName(defaultBrokerUrl1);
		connectionFactory.setPort(mqPort);
		connectionFactory.setChannel(mqChannel);
		connectionFactory.setQueueManager(mqQueueManager1);
		return connectionFactory;
	}

	@Bean("ConnectionFactory2")
	public ConnectionFactory connectionFactory2() throws JMSException {
		final MQConnectionFactory connectionFactory = new MQConnectionFactory();
		connectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
		connectionFactory.setHostName(defaultBrokerUrl2);
		connectionFactory.setPort(mqPort);
		connectionFactory.setChannel(mqChannel);
		connectionFactory.setQueueManager(mqQueueManager2);
		return connectionFactory;
	}

	@Bean("jmsTemplate1")
	public JmsTemplate jmsTemplate1() throws JMSException {
		final JmsTemplate template = new JmsTemplate();
		template.setConnectionFactory(connectionFactory1());
		template.setDefaultDestinationName(mqQueue);
		return template;
	}

	@Bean("jmsTemplate2")
	public JmsTemplate jmsTemplate2() throws JMSException {
		final JmsTemplate template = new JmsTemplate();
		template.setConnectionFactory(connectionFactory1());
		template.setDefaultDestinationName(mqQueue);
		return template;
	}

	@Bean
	public HttpUtils httpUtils() {
		return new HttpUtils();
	}

	@Bean
	public SSLConnectionSocketFactory sslConnectionSocketFactory() {
		SSLConnectionSocketFactory sslsf = null;
		try {
			final KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
			final URL keyStoreUrl = ApplicationConfig.class.getClassLoader().getResource(FILENAME_KEYSTORE);
			final InputStream keyStoreInput = new FileInputStream(new File(keyStoreUrl.getFile()));
			keyStore.load(keyStoreInput, keystorePasswd.toCharArray());
			// Trust own CA and all self-signed certs
			final SSLContext sslcontext = SSLContexts.custom()
					.loadTrustMaterial(keyStore,
							new TrustSelfSignedStrategy())
					.build();
			sslsf = new SSLConnectionSocketFactory(
					sslcontext,
					null,
					null,
					SSLConnectionSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return sslsf;
	}
}
