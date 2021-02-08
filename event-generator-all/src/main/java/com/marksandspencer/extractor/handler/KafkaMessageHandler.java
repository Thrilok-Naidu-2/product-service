package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.Product;
import com.marksandspencer.extractor.domain.kafka.RawProductEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {
    private KafkaMessageParser kafkaMessageParser;

    private EventCreationHandler eventCreationHandler;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public KafkaMessageHandler(final KafkaMessageParser kafkaMessageParser, EventCreationHandler eventCreationHandler) {
        this.kafkaMessageParser = kafkaMessageParser;
        this.eventCreationHandler = eventCreationHandler;
    }

    public void process(final ConsumerRecord<?, ?> record) {
        try {
            RawProductEvent rawProductEvent = kafkaMessageParser.unmarshalProductMessage(record);
            logger.info("Message Parsed successfully.");
            process(rawProductEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    public void process(final RawProductEvent message) {
        Product product = message.getFullDocument();
        logWithMessageId(product);
        logWithIDocNumber(product);
        logger.info("Processing message.");
        eventCreationHandler.process(message);
    }

    private void logWithMessageId(final Product product) {
        String messageId = product.getMessageId();
        MDC.put("messageId", messageId);

    }

    private void logWithIDocNumber(final Product product) {
        String iDocNum = product.getSourceTransactionId();
        MDC.put("idocNumber", iDocNum);

    }
}
