package com.marksandspencer.extractor.mq;


import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;


@Component
@Profile({"stage", "dev", "prod"})
public class MqSecondaryListener {

    @Autowired
    private MqListener mqListener;

    @JmsListener(destination = "${mq.queue}", containerFactory = "defaultJmsListenerContainerFactory2")
    public void receiveMessage(TextMessage message) throws JMSException {
        mqListener.messageProcessing(message, "Processing Secondary MQ message");
    }


}
