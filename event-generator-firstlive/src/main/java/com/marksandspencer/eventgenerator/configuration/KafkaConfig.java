package com.marksandspencer.eventgenerator.configuration;

import com.marksandspencer.eventgenerator.kafka.KafkaMessageSender;
import com.marksandspencer.eventgenerator.kafka.Listener;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

@Configuration
@EnableKafka
public class KafkaConfig {

    @Autowired
    private KafkaProperties kafkaProperties;

    @Bean
    public Listener listener() {
        return new Listener();
    }

    @Bean
    public KafkaMessageSender kafkaMessageSender() {
        return new KafkaMessageSender(new KafkaProducer<>(kafkaProperties.buildProducerProperties()));
    }

}
