package com.marksandspencer.stack.configuration;

import com.ibm.mq.jms.MQConnectionFactory;
import com.ibm.msg.client.wmq.WMQConstants;
import com.mongodb.MongoClientOptions;
import org.hibernate.validator.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.core.JmsTemplate;

import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.validation.constraints.NotNull;
import java.net.URI;

@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "product")
public class ApplicationConfig {

	private static final String DEFAULT_BROKER_URL = "dev-eun-mqqm-es-pip-0001.northeurope.cloudapp.azure.com";

	private static final String MQ_QUEUE = "MS_AZ.ARTICLE_DISTR_CDF_I0016.ERQ";

	private static final String MQ_QUEUE_MGR = "AZMQES01";

	private static final String MQ_CHANNEL = "CONNECT.SVRCONN";

	@NotNull
	private String endpoint;

	@NotBlank
	private String apiKey;

	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}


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

	@Bean
	public ConnectionFactory connectionFactory() throws JMSException {
		final MQConnectionFactory connectionFactory = new MQConnectionFactory();
		connectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
		connectionFactory.setHostName(DEFAULT_BROKER_URL);
		connectionFactory.setPort(9414);
		connectionFactory.setChannel(MQ_CHANNEL);
		connectionFactory.setQueueManager(MQ_QUEUE_MGR);
		return connectionFactory;
	}

	@Bean
	public JmsTemplate jmsTemplate() throws JMSException {
		final JmsTemplate template = new JmsTemplate();
		template.setConnectionFactory(connectionFactory());
		template.setDefaultDestinationName(MQ_QUEUE);
		return template;
	}

	@Bean
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return MongoClientOptions.builder().sslEnabled(true).build();
		} else {
			return MongoClientOptions.builder().sslEnabled(false).build();
		}
	}
}
