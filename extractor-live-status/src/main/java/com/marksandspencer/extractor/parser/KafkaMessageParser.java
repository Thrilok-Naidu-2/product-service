package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.ProductLiveEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class KafkaMessageParser {

    @Autowired
    private ObjectMapper jacksonObjectMapper;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public ProductLiveEvent unmarshal(final ConsumerRecord<?, ?> record) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(record.offset()));
            logger.info("Reading message from Kafka");
            ProductLiveEvent productLiveEvent = unmarshal((String) record.value());
            logger.info("Message successfully read from Kafka : " + productLiveEvent);
            return productLiveEvent;
        } catch (Exception e) {
            logger.error("Message unsuccessfully read from Kafka due to invalid event.", e);
            throw e;
        }
    }

    public ProductLiveEvent unmarshal(final String json) {
        ProductLiveEvent  productLiveEvent = null;
        try {
            productLiveEvent = jacksonObjectMapper.readValue(json, ProductLiveEvent.class);

        } catch (Exception e) {
            logger.error("Message Parsing Failed ", e);
        }
        return productLiveEvent;

    }

}
