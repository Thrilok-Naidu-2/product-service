package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.event.ReferenceDataDeltaEvent;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.exception.KafkaException;
import com.thoughtworks.xstream.XStream;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class KafkaMessageParser {

    @Autowired
    @Qualifier("i0016XStream")
    private XStream xStream;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public I0016Message unmarshalI0016Message(final ConsumerRecord<?, ?> record) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(record.offset()));
            MDC.put("partition", Objects.toString(record.partition()));
            //logger.info("Reading message from Kafka");
            I0016Message i0016Message = unmarshalI0016Message((String) record.value());
            //logger.info("Message successfully read from Kafka");
            return i0016Message;
        } catch (KafkaException e) {
            logger.error("Kafka Exception Error", e);
            throw e;
        } catch (Exception e) {
            logger.info("Message unsuccessfully read from Kafka due to invalid XML.", e);
            throw e;
        }
    }

    public I0016Message unmarshalI0016Message(final String xml) {
        return (I0016Message) xStream.fromXML(xml);
    }

    public ReferenceDataDeltaEvent parseReferenceDataDeltaEvent(final ConsumerRecord<?, ?> record) throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue((String) record.value(), ReferenceDataDeltaEvent.class);
    }
}
