package com.marksandspencer.eventgenerator.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.eventgenerator.domain.kafka.RawEvent;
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

    ObjectMapper objectMapper;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public KafkaMessageParser(final ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public RawEvent unmarshalMessage(ConsumerRecord<?, ?> record) {
        RawEvent rawEvent = null;
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(record.offset()));
            logger.debug("Reading message from Kafka");
            rawEvent = objectMapper.readValue(record.value().toString(), RawEvent.class);

            logger.debug("Message successfully read from Kafka");
        } catch (Exception e) {
            logger.error("Message unsuccessfully read from Kafka due to invalid json..", e);
        }
        return rawEvent;
    }
}
