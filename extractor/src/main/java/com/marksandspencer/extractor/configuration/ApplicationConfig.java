package com.marksandspencer.extractor.configuration;

import com.marksandspencer.eventhub.service.EventHubService;
import com.marksandspencer.events.integrity.service.EventIntegrityService;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.mq.I0022Message;
import com.marksandspencer.extractor.utils.EnumConverterFactory;
import com.marksandspencer.extractor.utils.EnumToStringConverter;

import com.marksandspencer.extractor.utils.SizeLookupKeyToStringConverter;
import com.marksandspencer.extractor.utils.StringToSizeLookupKeyConverter;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import com.thoughtworks.xstream.XStream;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.GenericConverter;
import org.springframework.core.convert.support.ConversionServiceFactory;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.core.convert.support.GenericConversionService;
import org.springframework.data.mongodb.MongoDbFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.CustomConversions;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.Arrays;
import java.util.Collection;
import java.util.Formatter;
import java.util.List;

@EnableWebMvc
@EnableSpringDataWebSupport
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor"})
public class ApplicationConfig extends WebMvcConfigurerAdapter {

	/**
	 * This is used in the Product persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	/**
	 * This is used in the ProductDeleted  persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.productDeletedCollectionName}")
	private String productDeletedCollectionName;

	@Bean
	public EventIntegrityService eventIntegrityService() {
		return new EventIntegrityService();
	}

	@Bean
	public EventHubService eventHubService(@Value("${eventhub.sasKey}") final String sasKey,
										   @Value("${eventhub.sasKeyName}") final String sasKeyName,
										   @Value("${eventhub.nameSpaceName}") final String nameSpaceName,
										   @Value("${eventhub.eventHubName}") final String eventHubName) {
		return new EventHubService(sasKey, sasKeyName, nameSpaceName, eventHubName, null);
	}


	@Bean
	@Profile("!test")
	public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
		} else {
			return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
		}
	}

	@Bean
	@Profile("!test")
	public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClient(mongoClientURI(databaseConfig, securityConfig));
	}

	@Bean
	@Profile("test")
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		} else {
			return MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		}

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

	@Bean
	public XStream i0016XStream() {
		return XStreamFactory.buildXStream(I0016Message.class);
	}

	@Bean
	public XStream i0022XStream() {
		return XStreamFactory.buildXStream(I0022Message.class);
	}

	@Bean
	SpringBootMetricsCollector springBootMetricsCollector(final Collection<PublicMetrics> publicMetrics) {
		final SpringBootMetricsCollector springBootMetricsCollector = new SpringBootMetricsCollector(publicMetrics);
		springBootMetricsCollector.register();
		return springBootMetricsCollector;
	}


	/**
	 * Servlet registration bean.
	 *
	 * @return the servlet registration bean
	 */
	@Bean
	ServletRegistrationBean servletRegistrationBean() {
		DefaultExports.initialize();
		return new ServletRegistrationBean(new MetricsServlet(), "/metrics");
	}

	@Bean
	ValidationJsonUtils validationJsonUtils() {
		return new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");
	}

	@Bean
	public MongoTemplate mongoTemplate(MongoDbFactory mongoDbFactory, MongoMappingContext context,
									   EnumToStringConverter enumToStringConverter,
									   StringToSizeLookupKeyConverter stringToSizeLookupKeyConverter,
									   SizeLookupKeyToStringConverter sizeLookupKeyToStringConverter
	) {


		MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDbFactory), context);

		mappingMongoConverter.setCustomConversions(new CustomConversions(Arrays.asList(enumToStringConverter, new EnumConverterFactory(), stringToSizeLookupKeyConverter, sizeLookupKeyToStringConverter)));

		MongoTemplate mongoTemplate = new MongoTemplate(mongoDbFactory, mappingMongoConverter);
		mappingMongoConverter.afterPropertiesSet();

		return mongoTemplate;
	}


}
