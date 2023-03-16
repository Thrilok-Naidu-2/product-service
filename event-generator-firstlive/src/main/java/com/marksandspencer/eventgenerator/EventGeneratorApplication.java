package com.marksandspencer.eventgenerator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableConfigurationProperties
@EnableAutoConfiguration
@EnableKafka
public class EventGeneratorApplication {

    public static void main(final String[] args) {

        SpringApplication.run(EventGeneratorApplication.class, args);
    }


}

