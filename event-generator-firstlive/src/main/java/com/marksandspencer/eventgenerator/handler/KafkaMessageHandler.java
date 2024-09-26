package com.marksandspencer.eventgenerator.handler;

import com.marksandspencer.eventgenerator.domain.kafka.Product;
import com.marksandspencer.eventgenerator.domain.kafka.RawEvent;
import com.marksandspencer.eventgenerator.parser.KafkaMessageParser;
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

    public void process(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            RawEvent rawEvent = kafkaMessageParser.unmarshalMessage(consumerRecord);
            logger.info("Message Parsed successfully.");
            process(rawEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    public void process(final RawEvent message) {
        Product product = message.getFullDocument();
        if (product != null) {
            logWithEventId(message);
            logWithProductId(product);
            eventCreationHandler.process(message);
        } else {
            logger.info("Ignored. Delete event"); // Here instead of delete event, we give consumers update that product status has become 08.
        }
    }


    private void logWithEventId(final RawEvent message) {
        RawEvent.IdData idData = message.getId();
        String data = idData.getData();
        MDC.put("eventId", data);

    }

    private void logWithProductId(final Product product) {
        String productId = product.getProductId();
        MDC.put("ProductId", productId);
    }

}
