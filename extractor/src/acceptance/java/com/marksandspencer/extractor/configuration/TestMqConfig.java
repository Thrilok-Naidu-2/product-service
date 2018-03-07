package com.marksandspencer.extractor.configuration;


import com.marksandspencer.extractor.handler.referencedata.I0022MessageProcessor;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.connection.JmsTransactionManager;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import javax.jms.ConnectionFactory;
import javax.jms.Session;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

@Configuration
@EnableJms
public class TestMqConfig {
	List<String> receivedMessages = new CopyOnWriteArrayList<>();

	@Bean
	public PlatformTransactionManager platformTransactionManager(ConnectionFactory connectionFactory) {
		return new JmsTransactionManager(connectionFactory);
	}

	@Bean
	public DefaultJmsListenerContainerFactory defaultJmsListenerContainerFactory(PlatformTransactionManager transactionManager, ConnectionFactory connectionFactory) {
		DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
		factory.setConnectionFactory(connectionFactory);
		factory.setTransactionManager(transactionManager);
		factory.setConcurrency("5-10");
		factory.setSessionAcknowledgeMode(Session.CLIENT_ACKNOWLEDGE);
		factory.setSessionTransacted(true);
		return factory;
	}

	@Bean
	public JmsTemplate jmsTemplate(ConnectionFactory connectionFactory) {
		JmsTemplate jmsTemplate = new JmsTemplate(connectionFactory);
		return jmsTemplate;
	}

	@Bean
	public Consumer<String> messageConsumer() {
		return receivedMessages::add;
	}

	public boolean hasReceivedMessages() {
		return !receivedMessages.isEmpty();
	}

	//TODO temporary solution, just to make the tests passing until fully developed
	@Bean
	public I0022MessageProcessor i0022MessageProcessor() {
		return Mockito.mock(I0022MessageProcessor.class);
	}

}