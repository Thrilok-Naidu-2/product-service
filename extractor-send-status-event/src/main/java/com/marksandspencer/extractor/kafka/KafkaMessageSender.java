package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.Event;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.statusEvent.topic}")
    private String topic;

    private final KafkaTemplate<String, Event> kafkaTemplate;

    @Autowired
    public KafkaMessageSender(final KafkaTemplate<String, Event> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public Event sendMessage(final Event event) throws Exception {
        try {
            logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", event, topic);
            ProducerRecord<String, Event> producerRecord = new ProducerRecord<>(topic, event);
            Future<SendResult<String, Event>> recordSent = kafkaTemplate.send(producerRecord);
            RecordMetadata messageMetaData = recordSent.get().getRecordMetadata();
            logger.info("Recording partition: {} , offset: {}, topic: {}", messageMetaData.partition(), messageMetaData.offset(), messageMetaData.topic());
            kafkaTemplate.flush();
        } catch (Exception exception) {
            logger.error("Kafka processing failed: {}", exception.getMessage());
            throw exception;
        }
        return event;
    }
}
