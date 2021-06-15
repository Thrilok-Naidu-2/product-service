package com.marksandspencer.extractor.configuration;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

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

	@Bean
	public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
		return MongoClientSettings
				.builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
				.applyToSslSettings(builder -> builder.enabled(databaseConfig.isAzureConn()))
				.applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(
						databaseConfig.getMaxConnectionIdleTimeInMs(), MILLISECONDS))
				.build();
	}

	@Bean
	public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
		return MongoClients.create(mongoClientSettings(databaseConfig));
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
