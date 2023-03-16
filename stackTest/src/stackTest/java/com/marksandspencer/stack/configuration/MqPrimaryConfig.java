package com.marksandspencer.stack.configuration;

import com.ibm.mq.jms.MQQueueConnectionFactory;
import com.ibm.msg.client.wmq.WMQConstants;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.jms.Session;
import javax.net.ssl.SSLContext;
import java.util.function.Consumer;

@Configuration
@EnableJms
@EnableTransactionManagement
public class MqPrimaryConfig {
    @Value("${mq.host1}")
    private String host1;

    @Value("${mq.host2}")
    private String host2;

    @Value("${mq.queue}")
    private String queue;

    @Value("${mq.queueI022}")
    private String queueI022;

    @Value("${mq.queue-manager1}")
    private String queueManager1;

    @Value("${mq.queue-manager2}")
    private String queueManager2;

    @Value("${mq.port}")
    private Integer port;

    @Value("${mq.channel}")
    private String channel;

    @Value("${mq.receive-timeout}")
    private long receiveTimeout;

    @Value("${mq.sSLCipherSuite}")
    private String sSLCipherSuite;

    @Bean
    public DefaultJmsListenerContainerFactory defaultJmsListenerContainerFactory1( @Qualifier("ConnectionFactory1") ConnectionFactory mqQueueConnectionFactory1) {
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
        template.setDefaultDestinationName(queue);
        return template;
    }

    @Bean("jmsTemplate2")
    public JmsTemplate jmsTemplate2(SSLContext sslContext) throws JMSException {
        final JmsTemplate template = new JmsTemplate();
        template.setConnectionFactory(mqQueueConnectionFactory2(sslContext));
        template.setDefaultDestinationName(queue);
        return template;
    }

    @Bean("jmsTemplateI022")
    public JmsTemplate jmsTemplateI022(SSLContext sslContext) throws JMSException {
        final JmsTemplate template = new JmsTemplate();
        template.setConnectionFactory(mqQueueConnectionFactory2(sslContext));
        template.setDefaultDestinationName(queueI022);
        return template;
    }

    @Bean("ConnectionFactory1")
    @Primary
    public MQQueueConnectionFactory mqQueueConnectionFactory1(SSLContext sslContext) throws JMSException {
        MQQueueConnectionFactory mqQueueConnectionFactory = new MQQueueConnectionFactory();
        mqQueueConnectionFactory.setConnectionNameList(host1);
        mqQueueConnectionFactory.setHostName(host1);
        mqQueueConnectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
        mqQueueConnectionFactory.setCCSID(1208);
        mqQueueConnectionFactory.setChannel(channel);
        mqQueueConnectionFactory.setPort(port);
        mqQueueConnectionFactory.setQueueManager(queueManager1);
        mqQueueConnectionFactory.setSSLCipherSuite(sSLCipherSuite);
        mqQueueConnectionFactory.setSSLSocketFactory(sslContext.getSocketFactory());

        return mqQueueConnectionFactory;
    }

    @Bean("ConnectionFactory2")
    public MQQueueConnectionFactory mqQueueConnectionFactory2(SSLContext sslContext) throws JMSException {
        MQQueueConnectionFactory mqQueueConnectionFactory = new MQQueueConnectionFactory();
        mqQueueConnectionFactory.setConnectionNameList(host2);
        mqQueueConnectionFactory.setHostName(host2);
        mqQueueConnectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
        mqQueueConnectionFactory.setCCSID(1208);
        mqQueueConnectionFactory.setChannel(channel);
        mqQueueConnectionFactory.setPort(port);
        mqQueueConnectionFactory.setQueueManager(queueManager2);
        mqQueueConnectionFactory.setSSLCipherSuite(sSLCipherSuite);
        mqQueueConnectionFactory.setSSLSocketFactory(sslContext.getSocketFactory());

        return mqQueueConnectionFactory;
    }

    @Bean
    public Consumer<String> messageConsumer() {
        return System.out::println;
    }
}
