package com.marksandspencer.extractor.mq;

import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;


@Component
public class MqPrimaryListener {

    @Autowired
    private MqListener mqListener;

    @JmsListener(destination = "${mq.queue}", containerFactory = "defaultJmsListenerContainerFactory1")
    public void receiveMessage(TextMessage message) throws JMSException {
        mqListener.messageProcessing(message, "Processing Primary MQ message");
    }

}
