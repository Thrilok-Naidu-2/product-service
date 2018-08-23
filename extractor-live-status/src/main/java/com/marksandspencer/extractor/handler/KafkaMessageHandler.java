package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductLiveEvent;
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
    private ProductLiveEventHandler productLiveEventHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> record) {
        try {
            ProductLiveEvent productLiveEvent = kafkaMessageParser.unmarshal(record);
            process(productLiveEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final ProductLiveEvent event) {
        logWithMessageId(event);
        logger.info("Processing Event.");
        productLiveEventHandler.processEvent(event);
    }

    private void logWithMessageId(final ProductLiveEvent productLiveEvent) {
        if (productLiveEvent != null && productLiveEvent.getEventId() != null) {
            String eventId = productLiveEvent.getEventId();
            MDC.put("eventId", eventId);
        } else {
            logger.warn("No Event ID found for message");
        }
    }

}
