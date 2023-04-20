package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.marksandspencer.utils.logging.LoggingFilter;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import java.util.Arrays;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@ComponentScan(value = {"com.marksandspencer.utils.enumconverters"})
@Configuration
public class ApplicationConfig {

    /**
     * This is used in the Product persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${product.uuid.key:x-transaction-id}")
    private String appUuidKey;

    @Value("${spring.data.mongodb.dataExtractStatusCollectionName}")
    private String dataExtractStatusCollectionName;

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    public String getDataExtractStatusCollectionName() {
        return dataExtractStatusCollectionName;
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
    public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDatabaseFactory, MongoMappingContext context,
                                       EnumToStringConverter enumToStringConverter , EnumConverterFactory enumConverterFactory) {
        MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDatabaseFactory), context);
        mappingMongoConverter.setCustomConversions(new MongoCustomConversions(Arrays.asList(enumToStringConverter, enumConverterFactory)));
        MongoTemplate mongoTemplate = new MongoTemplate(mongoDatabaseFactory, mappingMongoConverter);
        mappingMongoConverter.afterPropertiesSet();
        return mongoTemplate;
    }

    @Bean
    public FilterRegistrationBean<LoggingFilter> filterBean() {
        final FilterRegistrationBean<LoggingFilter> filterRegBean = new FilterRegistrationBean<>();
        filterRegBean.setFilter(new LoggingFilter(appUuidKey, true));
        filterRegBean.addUrlPatterns("/api/products/v1/*");
        filterRegBean.setEnabled(Boolean.TRUE);
        filterRegBean.setName("Requestloggingfilter");
        return filterRegBean;
    }

}
