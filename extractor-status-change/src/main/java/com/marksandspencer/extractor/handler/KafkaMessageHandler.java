package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusChangeEvent;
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
    private StatusChangeEventHandler statusChangeEventHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> record) {
        try {
            ProductStatusChangeEvent productStatusChangeEvent = kafkaMessageParser.unmarshal(record);
            process(productStatusChangeEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final ProductStatusChangeEvent event) {
        logWithEventId(event);
        logger.info("Processing Event.");
        statusChangeEventHandler.processEvent(event);
    }

    private void logWithEventId(final ProductStatusChangeEvent productStatusChangeEvent) {
        if (productStatusChangeEvent != null && productStatusChangeEvent.getEventId() != null) {
            String eventId = productStatusChangeEvent.getEventId();
            MDC.put("eventId", eventId);
        } else {
            logger.warn("No Event ID found for message");
        }
    }

}
