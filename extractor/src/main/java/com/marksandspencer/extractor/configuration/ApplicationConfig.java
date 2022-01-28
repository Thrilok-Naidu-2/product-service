package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.utils.ProductEnumMapping;
import com.marksandspencer.extractor.utils.SizeLookupKeyToStringConverter;
import com.marksandspencer.extractor.utils.StringToSizeLookupKeyConverter;
import com.marksandspencer.kafkaeventhub.service.KafkaEventIntegrityService;
import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.thoughtworks.xstream.XStream;
import nl.altindag.ssl.SSLFactory;
import org.apache.commons.lang3.StringUtils;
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
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.net.ssl.SSLContext;
import java.nio.file.Paths;
import java.util.Arrays;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@EnableWebMvc
@EnableSpringDataWebSupport
@EnableCaching
@Configuration
@EnableMongoAuditing
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor", "com.marksandspencer.kafkaeventhub" }, excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"))
public class ApplicationConfig implements WebMvcConfigurer {

	private static final String APPLICATION_NAME = "product-service-extractor";

	private static final String APPLICATION_NAME_TEST = "product-service-extractor-test";

	/**
	 * This is used in the Product persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	/**
	 * This is used in the ProductDeleted  persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.productDeletedCollectionName}")
	private String productDeletedCollectionName;

	@Value("${spring.data.mongodb.kafkaEventHistoryCollectionName}")
	private String kafkaEventHistoryCollectionName;

	@Bean
	public KafkaEventIntegrityService eventIntegrityService() {
		return new KafkaEventIntegrityService();
	}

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

	@Bean
	public XStream i0016XStream() {
		return XStreamFactory.buildXStream(I0016Message.class);
	}

	@Bean
	public XStream i0022XStream() {
		return XStreamFactory.buildXStream(I0022Message.class);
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
		return new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");
	}


	@Bean
	public SSLContext sslContext() throws Exception {
		String keystorePath = System.getenv("JAVAX_NET_SSL_KEYSTORE_PATH");
		String keystorePassword = System.getenv("JAVAX_NET_SSL_KEYSTOREPASSWORD");
		String truststorePath = System.getenv("JAVAX_NET_SSL_TRUSTSTORE_PATH");
		String truststorePassword = System.getenv("JAVAX_NET_SSL_TRUSTSTOREPASSWORD");
		var sslFactorBuilder = SSLFactory.builder();
		if (StringUtils.isNotBlank(keystorePath) && StringUtils.isNotBlank(keystorePassword)) {
			sslFactorBuilder.withIdentityMaterial(Paths.get(keystorePath), keystorePassword.toCharArray(), "jks");
		}
		sslFactorBuilder.withDefaultTrustMaterial();
		if (StringUtils.isNotBlank(truststorePath) && StringUtils.isNotBlank(truststorePassword)) {
			sslFactorBuilder.withTrustMaterial(Paths.get(truststorePath), truststorePassword.toCharArray(), "jks");
		}
		sslFactorBuilder.withProtocols("TLSv1.2");
		return sslFactorBuilder.build().getSslContext();
	}

	@Bean
	public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDatabaseFactory, MongoMappingContext context,
									   EnumToStringConverter enumToStringConverter,
									   EnumConverterFactory converterFactory,
									   StringToSizeLookupKeyConverter stringToSizeLookupKeyConverter,
									   SizeLookupKeyToStringConverter sizeLookupKeyToStringConverter,
									   ProductEnumMapping enumMap) {
		enumMap.initializeEnumValues();
		MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDatabaseFactory), context);

		mappingMongoConverter.setCustomConversions(new MongoCustomConversions(Arrays.asList(stringToSizeLookupKeyConverter, sizeLookupKeyToStringConverter, enumToStringConverter, converterFactory)));

		MongoTemplate mongoTemplate = new MongoTemplate(mongoDatabaseFactory, mappingMongoConverter);
		mappingMongoConverter.afterPropertiesSet();

		return mongoTemplate;
	}

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	public String getProductDeletedCollectionName() {
		return productDeletedCollectionName;
	}

	public void setProductDeletedCollectionName(String productDeletedCollectionName) {
		this.productDeletedCollectionName = productDeletedCollectionName;
	}

	public String getKafkaEventHistoryCollectionName() {
		return kafkaEventHistoryCollectionName;
	}

	public void setKafkaEventHistoryCollectionName(String kafkaEventHistoryCollectionName) {
		this.kafkaEventHistoryCollectionName = kafkaEventHistoryCollectionName;
	}

}
