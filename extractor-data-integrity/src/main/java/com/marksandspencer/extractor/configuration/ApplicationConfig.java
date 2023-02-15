package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.utils.ProductEnumMapping;
import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.thoughtworks.xstream.XStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@EnableWebMvc
@EnableCaching
@Configuration
@EnableMongoAuditing
@EnableMongoRepositories(basePackages = "com.marksandspencer.extractor.repository")
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor"}, excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"))
public class ApplicationConfig implements WebMvcConfigurer {

	@Value("${spring.data.mongodb.productCollectionName}")
	private String productCollectionName;

	@Value("${spring.data.mongodb.deletedProductCollectionName}")
	private String deletedProductCollectionName;

	@Value("${spring.data.mongodb.deletedProductFirstliveCollectionName}")
	private String deletedProductFirstliveCollectionName;

	@Value("${spring.data.mongodb.productFirstliveCollectionName}")
	private String productFirstliveCollectionName;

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

	public String getProductCollectionName() {
		return productCollectionName;
	}

	public void setProductCollectionName(final String productCollectionName) {
		this.productCollectionName = productCollectionName;
	}

	public String getDeletedProductCollectionName() {
		return deletedProductCollectionName;
	}

	public void setDeletedProductCollectionName(String deletedProductCollectionName) {
		this.deletedProductCollectionName = deletedProductCollectionName;
	}

	public String getDeletedProductFirstliveCollectionName() {
		return deletedProductFirstliveCollectionName;
	}

	public void setDeletedProductFirstliveCollectionName(String deletedProductFirstliveCollectionName) {
		this.deletedProductFirstliveCollectionName = deletedProductFirstliveCollectionName;
	}

	public String getProductFirstliveCollectionName() {
		return productFirstliveCollectionName;
	}

	public void setProductFirstliveCollectionName(String productFirstliveCollectionName) {
		this.productFirstliveCollectionName = productFirstliveCollectionName;
	}

	@Bean
	public XStream i0882XStream() {
		return XStreamFactory.buildXStream(I0882Message.class);
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry
				.addMapping("/**")
				.allowedOrigins("*")
				.allowedMethods("GET", "POST");
	}

	@Bean
	ValidationJsonUtils validationJsonUtils() {
		return new ValidationJsonUtils("resource:data-integrity.schema.json");
	}

	@Bean
	public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDatabaseFactory, MongoMappingContext context,
									   EnumToStringConverter enumToStringConverter,
									   EnumConverterFactory converterFactory,
									   ProductEnumMapping enumMap) {

		enumMap.initializeEnumValues();

		MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDatabaseFactory), context);

		mappingMongoConverter.setCustomConversions(new MongoCustomConversions(Arrays.asList(enumToStringConverter, converterFactory)));

		MongoTemplate mongoTemplate = new MongoTemplate(mongoDatabaseFactory, mappingMongoConverter);
		mappingMongoConverter.afterPropertiesSet();

		return mongoTemplate;
	}
}