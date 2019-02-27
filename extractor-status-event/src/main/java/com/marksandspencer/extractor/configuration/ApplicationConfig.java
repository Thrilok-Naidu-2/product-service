package com.marksandspencer.extractor.configuration;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableWebMvc
@EnableCaching
@EnableMongoAuditing
@Configuration
@ComponentScan(value = {"com.marksandspencer.extractor"})
public class ApplicationConfig implements WebMvcConfigurer {

    private static final String APPLICATION_NAME = "product-service-extractor-status-event";

    private static final String APPLICATION_NAME_TEST = "product-service-extractor-status-event-test";


    /**
	 * This is used in the Live Product persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.deletedProductCollectionName}")
	private String deletedProductCollectionName;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Value("${security.azureConn:false}")
	private boolean azureConn;


	@Bean
	@Profile("!acceptanceTest")
	public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions
				.builder()
				.sslEnabled(azureConn)
				.applicationName(APPLICATION_NAME)
				.maxConnectionIdleTime(maxConnectionIdleTimeInMs));
	}

	@Bean
	@Profile("!acceptanceTest")
	public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClient(mongoClientURI(databaseConfig, securityConfig));
	}


	@Bean
	@Profile("acceptanceTest")
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        return MongoClientOptions
                .builder()
                .sslEnabled(azureConn)
                .applicationName(APPLICATION_NAME_TEST)
                .maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
	}


	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry
				.addMapping("/**")
				.allowedOrigins("*")
				.allowedMethods("GET", "POST");
	}

	public String getDeletedProductCollectionName() {
		return deletedProductCollectionName;
	}

	public void setDeletedProductCollectionName(String deletedProductCollectionName) {
		this.deletedProductCollectionName = deletedProductCollectionName;
	}
}
