package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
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
    private ProductUpdateHandler productUpdateHandler;

    @Autowired
    private ProductDeletionHandler productDeletionHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> record) {
        try {
            Long startTime = System.nanoTime();
            I0016Message i0016Message = kafkaMessageParser.unmarshal(record);
            Long endTime = System.nanoTime();
            logger.info("Temporary profiling: XML unmarshaling: " + (endTime - startTime));
            process(i0016Message);
            logger.info("Temporary profiling: Processing: " + (System.nanoTime() - endTime));
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final I0016Message message) {
        logWithMessageId(message);
        //logger.info("Processing message.");
        productDeletionHandler.processMessage(message);
        productUpdateHandler.processMessage(message);
    }

    private void logWithMessageId(final I0016Message i0016Message) {
        if (i0016Message != null && i0016Message.getHeader() != null) {
            String messageId = i0016Message.getHeader().getMessageId();
            MDC.put("messageId", messageId);
        } else {
            logger.warn("No Message ID found for message");
        }
    }

}
