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

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

    private static final String KAFKA_PUBLISH_EXCEPTION_MESSAGE = "Kafka publishing failed";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.dest-event-topic}")
    private String topic;

    private final KafkaTemplate<String, FirstliveEvent> kafkaTemplate;

    @Autowired
    public KafkaMessageSender(final KafkaTemplate<String, FirstliveEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(final FirstliveEvent firstliveEvent) throws InterruptedException {
        try {
            logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", firstliveEvent.getId(), this.topic);
            ProducerRecord<String, FirstliveEvent> producerRecord = new ProducerRecord<>(this.topic, firstliveEvent);
            Future<SendResult<String, FirstliveEvent>> kafkaRecord = kafkaTemplate.send(producerRecord);
            RecordMetadata metadata = kafkaRecord.get().getRecordMetadata();
            logger.info("Recording partition: {}, offset: {} , topic: {}",  metadata.partition(), metadata.offset(), this.topic);
            kafkaTemplate.flush();
        } catch (InterruptedException ie) {
            logger.error(KAFKA_PUBLISH_EXCEPTION_MESSAGE, ie);
            throw new InterruptedException(KAFKA_PUBLISH_EXCEPTION_MESSAGE);
        } catch (CancellationException ce) {
            logger.error(KAFKA_PUBLISH_EXCEPTION_MESSAGE, ce);
            throw new CancellationException(KAFKA_PUBLISH_EXCEPTION_MESSAGE);
        } catch (ExecutionException ee) {
            logger.error(KAFKA_PUBLISH_EXCEPTION_MESSAGE, ee);
        }
    }


}