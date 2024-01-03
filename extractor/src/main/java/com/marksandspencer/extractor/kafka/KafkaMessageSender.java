package com.marksandspencer.extractor.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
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

	@Value("${kafka.referenceDataDeltaEvent.topic}")
	private String topic;

	private final KafkaTemplate<String, String> kafkaTemplate;

	@Autowired
	public KafkaMessageSender(final KafkaTemplate<String, String> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	public Event sendMessage(final Event event) throws Exception {
		try {
			logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", event, topic);

			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL); // Exclude null fields

			String eventString = objectMapper.writeValueAsString(event);

			ProducerRecord<String, String> producerRecord = new ProducerRecord<>(topic, eventString);
			Future<SendResult<String, String>> record = kafkaTemplate.send(producerRecord);
			RecordMetadata metadata = record.get().getRecordMetadata();
			logger.info("Recording partition:{}, offset: {}, topic:{}", metadata.partition(), metadata.offset(),
					metadata.topic());
			kafkaTemplate.flush();
		} catch (Exception exception) {
			logger.info("Kafka processing failed: " + exception.getMessage());
			throw exception;
		}
		return event;
	}
}