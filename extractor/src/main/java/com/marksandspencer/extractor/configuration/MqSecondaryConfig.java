
package com.marksandspencer.extractor.configuration;


import com.ibm.mq.jakarta.jms.MQQueueConnectionFactory;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSException;
import jakarta.jms.Session;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.function.Consumer;
import javax.net.ssl.SSLContext;

import static com.ibm.msg.client.jakarta.wmq.common.CommonConstants.WMQ_CM_CLIENT;

@Configuration
@EnableJms
@EnableTransactionManagement
@Profile({"stage", "dev", "prod"})
public class MqSecondaryConfig {

    @Value("${mq.host2}")
    private String host2;

    @Value("${mq.queue-manager2}")
    private String queueManager2;

    @Value("${mq.port}")
    private Integer port;

    @Value("${mq.channel}")
    private String channel;

    @Value("${mq.queue}")
    private String queue;

    @Value("${mq.sSLCipherSuite}")
    private String sSLCipherSuite;

    @Bean
    public DefaultJmsListenerContainerFactory defaultJmsListenerContainerFactory2(@Qualifier("ConnectionFactory2") ConnectionFactory mqQueueConnectionFactory2) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(mqQueueConnectionFactory2);
        factory.setConcurrency("5-10");
        factory.setSessionAcknowledgeMode(Session.CLIENT_ACKNOWLEDGE);
        factory.setSessionTransacted(true);
        return factory;
    }


    @Bean("jmsTemplate2")
    public JmsTemplate jmsTemplate2(SSLContext sslContext) throws JMSException {
        final JmsTemplate template = new JmsTemplate();
        template.setConnectionFactory(mqQueueConnectionFactory2(sslContext));
        return template;
    }




    @Bean("ConnectionFactory2")
    public ConnectionFactory mqQueueConnectionFactory2(SSLContext sslContext) throws JMSException {
        MQQueueConnectionFactory mqQueueConnectionFactory = new MQQueueConnectionFactory();
        mqQueueConnectionFactory.setHostName(host2);
        mqQueueConnectionFactory.setTransportType(WMQ_CM_CLIENT);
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
