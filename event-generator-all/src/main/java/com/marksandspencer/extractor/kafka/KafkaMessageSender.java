package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.ProductEvent;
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

	private final KafkaTemplate<String, ProductEvent> kafkaTemplate;

	@Autowired
	public KafkaMessageSender(final KafkaTemplate<String, ProductEvent> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	public ProductEvent sendMessage(final ProductEvent productEvent) throws Exception {
		try {
			logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", productEvent.getId() , topic);
			ProducerRecord<String, ProductEvent> producerRecord = new ProducerRecord<>(topic, productEvent);
			producerRecord.headers().add("assortmentListType", productEvent.getData().getAssortmentListType().value().getBytes());
			Future<SendResult<String, ProductEvent>> record = kafkaTemplate.send(producerRecord);
			RecordMetadata metadata = record.get().getRecordMetadata();
			logger.info("Recording partition: {}, offset: {} , topic: {}",  metadata.partition(), metadata.offset() , metadata.topic());
			kafkaTemplate.flush();
		} catch (Exception exception) {
			logger.error("Kafka processing failed: " + exception.getMessage());
			throw exception;
		}
		return productEvent;
	}
}
