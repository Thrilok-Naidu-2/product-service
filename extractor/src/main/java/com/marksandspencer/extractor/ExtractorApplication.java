package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.SSLContextCustomizer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableConfigurationProperties
@EnableMongoRepositories(basePackages = {"com.marksandspencer.extractor.*", "com.marksandspencer.kafkaeventhub.*"})
@EnableMongoAuditing
@EnableAutoConfiguration(exclude = KafkaAutoConfiguration.class)
public class ExtractorApplication {

	public static void main(final String[] args) throws  Exception {
		SSLContextCustomizer.getInstance().customise();
		SpringApplication.run(ExtractorApplication.class, args);
	}
}