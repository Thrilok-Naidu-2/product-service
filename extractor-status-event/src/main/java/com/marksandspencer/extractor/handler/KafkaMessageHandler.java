package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusEvent;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Component
public class KafkaMessageHandler {

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private StatusEventHandler statusEventHandler;

    @Autowired
    private StatusEventDeletedProductHandler deletedProductHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final String  STATUS_CODE_DELETE = "08";

    public void process(final ConsumerRecord<?, ?> record) {
        MDC.put("offset", String.valueOf(record.offset()));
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
        if ( isDeletedProduct(event) ){
            deletedProductHandler.processEvent(event);
        } else {
            statusEventHandler.processEvent(event);
        }
    }

    private boolean isDeletedProduct(ProductStatusEvent event) {
        return STATUS_CODE_DELETE.equals(event.getEventMessages().get(0).getStatus())
                || deletedProductHandler.isDeletedProductExists(event.getEventMessages().get(0).getProductId());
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
