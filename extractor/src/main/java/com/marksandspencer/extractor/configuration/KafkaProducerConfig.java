package com.marksandspencer.extractor.configuration;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {
    // Configure the Kafka producer properties
    public Map<String, Object> createProducerProps() {
        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        return producerProps;
    }

    public ProducerFactory<String, String> createProducerFactory() {
        // Create the Kafka producer factory
        return new DefaultKafkaProducerFactory<>(createProducerProps());
    }

    public KafkaTemplate<String, String> createKafkaTemplate() {
        // Create the Kafka template
        return new KafkaTemplate<>(createProducerFactory());
    }

    // Use the Kafka template to send messages
    public void sendMessage() {
        KafkaTemplate<String, String> kafkaTemplate = createKafkaTemplate();
        kafkaTemplate.send("topicName", "key", "value");
    }
}