package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusEvent;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private StatusEventHandler statusEventHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> record) {
        try {
            ProductStatusEvent productStatusEvent = kafkaMessageParser.unmarshal(record);
            process(productStatusEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final ProductStatusEvent event) {
        logWithEventId(event);
        statusEventHandler.processEvent(event);
    }

    private void logWithEventId(final ProductStatusEvent productStatusEvent) {
        if (productStatusEvent != null && productStatusEvent.getEventId() != null) {
            String eventId = productStatusEvent.getEventId();
            MDC.put("eventId", eventId);
        } else {
            logger.warn("No Event ID found for message");
        }
    }

}
