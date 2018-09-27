package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
public class KafkaConfig {

    @Value("${kafka.bootstrap-server}")
    private String bootstrapServers;

    @Value("${kafka.group}")
    private String groupId;

    @Value("${kafka.concurrency}")
    private int concurrency;

    @Value("${kafka.acks}")
    private String acknowledgement;

    @Value("${kafka.maxrequest-size}")
    private String maxRequestSize;

    /* Producer Config */
    @Bean
    public Map<String, Object> producerConfigs() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG, acknowledgement);
        props.put(ProducerConfig.MAX_REQUEST_SIZE_CONFIG, maxRequestSize);

        return props;
    }

    @Bean
    public KafkaMessageSender kafkaMessageSender() {
        return new KafkaMessageSender(new KafkaProducer<>(producerConfigs()));
    }
}
