package com.marksandspencer.extractor.configuration;

import com.ibm.mq.jms.MQQueueConnectionFactory;
import com.ibm.msg.client.wmq.WMQConstants;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.connection.CachingConnectionFactory;
import org.springframework.jms.connection.JmsTransactionManager;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.jms.Session;
import javax.net.ssl.SSLContext;
import java.util.function.Consumer;

@Configuration
@EnableJms
@EnableTransactionManagement
@Profile({"!acceptanceTest"})
public class MqPrimaryConfig {
	@Value("${mq.host1}")
	private String host1;

	@Value("${mq.queue-manager1}")
	private String queueManager1;

	@Value("${mq.port}")
	private Integer port;

	@Value("${mq.channel}")
	private String channel;

	@Value("${mq.username}")
	private String username;

	@Value("${mq.password}")
	private String password;

	@Value("${mq.queue}")
	private String queue;

	@Value("${mq.receive-timeout}")
	private long receiveTimeout;

	@Value("${mq.sSLCipherSuite}")
	private String sSLCipherSuite;

	@Bean
	public DefaultJmsListenerContainerFactory defaultJmsListenerContainerFactory1(@Qualifier("ConnectionFactory1") ConnectionFactory mqQueueConnectionFactory1) {
		DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
		factory.setConnectionFactory(mqQueueConnectionFactory1);
		factory.setConcurrency("5-10");
		factory.setSessionAcknowledgeMode(Session.CLIENT_ACKNOWLEDGE);
		factory.setSessionTransacted(true);
		return factory;
	}


    @Bean("jmsTemplate1")
	public JmsTemplate jmsTemplate1(SSLContext sslContext) throws JMSException {
		final JmsTemplate template = new JmsTemplate();
		template.setConnectionFactory(mqQueueConnectionFactory1(sslContext));
		return template;
	}


	@Bean("ConnectionFactory1")
	@Primary
	public MQQueueConnectionFactory mqQueueConnectionFactory1(SSLContext sslContext) throws JMSException {
		MQQueueConnectionFactory mqQueueConnectionFactory = new MQQueueConnectionFactory();
		mqQueueConnectionFactory.setHostName(host1);
		mqQueueConnectionFactory.setCCSID(1208);
		mqQueueConnectionFactory.setChannel(channel);
		mqQueueConnectionFactory.setPort(port);
		mqQueueConnectionFactory.setQueueManager(queueManager1);
		mqQueueConnectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
		mqQueueConnectionFactory.setSSLCipherSuite(sSLCipherSuite);
		mqQueueConnectionFactory.setSSLSocketFactory(sslContext.getSocketFactory());



		return mqQueueConnectionFactory;
	}

	@Bean
	@Primary
	public CachingConnectionFactory cachingConnectionFactory(MQQueueConnectionFactory mqQueueConnectionFactory) {
		CachingConnectionFactory cachingConnectionFactory = new CachingConnectionFactory();
		cachingConnectionFactory.setTargetConnectionFactory(mqQueueConnectionFactory);
		cachingConnectionFactory.setSessionCacheSize(500);
		cachingConnectionFactory.setReconnectOnException(true);
		return cachingConnectionFactory;
	}

	@Bean
	public PlatformTransactionManager transactionManager(CachingConnectionFactory cachingConnectionFactory) {
		JmsTransactionManager jmsTransactionManager = new JmsTransactionManager();
		jmsTransactionManager.setConnectionFactory(cachingConnectionFactory);
		return jmsTransactionManager;
	}

	@Bean
	public Consumer<String> messageConsumer() {
		return System.out::println;
	}
}