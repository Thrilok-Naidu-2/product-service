package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.Product;
import com.marksandspencer.extractor.domain.kafka.RawProductEvent;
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
        System.out.println("dockey" + message.getDocumentKey());
        System.out.println("sclustertime" + message.getClusterTime());
        System.out.println("op type" + message.getOperationType());
        System.out.println("id" + message.getId());
        System.out.println("fulldoc" + message.getFullDocument());


        logWithMessageId(product);
        logWithEventId(message);
        logWithIDocNumberAndProductId(product);
        eventCreationHandler.process(message);
    }

    private void logWithMessageId(final Product product) {
        String messageId = product.getMessageId();
        MDC.put("messageId", messageId);

    }

    private void logWithEventId(final RawProductEvent message) {
        RawProductEvent.IdData idData = message.getId();
        String data = idData.getData();
        MDC.put("eventId", data);

    }

    private void logWithIDocNumberAndProductId(final Product product) {
        String iDocNum = product.getSourceTransactionId();
        String productId = product.getId();
        MDC.put("idocNumber", iDocNum);
        MDC.put("productId", productId);
    }
}
