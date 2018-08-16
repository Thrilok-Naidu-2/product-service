package com.marksandspencer.extractor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableConfigurationProperties
@ComponentScan(basePackages = {"com.marksandspencer.*"})
@EnableMongoRepositories(basePackages = {"com.marksandspencer.*"})
@EnableMongoAuditing
public class ExtractorApplication {

	public static void main(final String[] args) {
		SpringApplication.run(ExtractorApplication.class, args);
	}
}
