package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.apache.kafka.clients.producer.KafkaProducer;
import com.marksandspencer.extractor.kafka.Listener;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;


import java.util.HashMap;
import java.util.Map;

import static org.springframework.kafka.listener.ContainerProperties.AckMode.MANUAL_IMMEDIATE;

@Configuration
@EnableKafka
public class KafkaConfig {

    @Autowired
    private KafkaProperties kafkaProperties;

    @Bean
    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, String>> kafkaListenerContainerFactory() {
        final ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        factory.getContainerProperties().setPollTimeout(10000);
        factory.getContainerProperties().setAckMode(MANUAL_IMMEDIATE);
        factory.getContainerProperties().setSyncCommits(true);
        return factory;
    }

    @Bean
    public ConsumerFactory<String, String> consumerFactory() {
        ConsumerFactory<String, String> kafkaConsumerFactory = new DefaultKafkaConsumerFactory<>(consumerConfigs(),
                new StringDeserializer(), new StringDeserializer());
        return kafkaConsumerFactory;
    }

    @Bean
    public Map<String, Object> consumerConfigs() {
        final Map<String, Object> propsMap = new HashMap<>(kafkaProperties.buildConsumerProperties());
        return propsMap;
    }

    /* Producer Config */
    @Bean
    public Map<String, Object> producerConfigs() {
        final Map<String, Object> propsMap = new HashMap<>(kafkaProperties.buildProducerProperties());
        return propsMap;
    }

    @Bean
    public Listener listener() {
        return new Listener();
    }

    @Bean
    public KafkaMessageSender kafkaMessageSender() {
        return new KafkaMessageSender(new KafkaProducer<>(producerConfigs()));
    }

}
