package com.marksandspencer.eventgenerator.kafka;

import com.marksandspencer.eventgenerator.domain.event.FirstliveEvent;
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

    @Value("${kafka.dest-event-topic}")
    private String topic;

    private final KafkaTemplate<String, FirstliveEvent> kafkaTemplate;

    @Autowired
    public KafkaMessageSender(final KafkaTemplate<String, FirstliveEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public FirstliveEvent sendMessage(final FirstliveEvent firstliveEvent) throws Exception {
        try {
            logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", firstliveEvent.getId() , topic);
            ProducerRecord<String, FirstliveEvent> producerRecord = new ProducerRecord<>(topic, firstliveEvent);
            Future<SendResult<String, FirstliveEvent>> record = kafkaTemplate.send(producerRecord);
            RecordMetadata metadata = record.get().getRecordMetadata();
            logger.info("Recording partition: {}, offset: {} , topic: {}",  metadata.partition(), metadata.offset() , metadata.topic());
            kafkaTemplate.flush();
        } catch (Exception exception) {
            logger.error("Kafka processing failed: " + exception.getMessage());
            throw exception;
        }
        return firstliveEvent;
    }


}