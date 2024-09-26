package com.marksandspencer.extractor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories(basePackages = {"com.marksandspencer.extractor.*", "com.marksandspencer.kafkaeventhub.*"})
@EnableMongoAuditing
@EnableKafka
public class ExtractorApplication {

    public static void main(final String[] args) throws  Exception {
        SpringApplication.run(ExtractorApplication.class, args);
    }
}