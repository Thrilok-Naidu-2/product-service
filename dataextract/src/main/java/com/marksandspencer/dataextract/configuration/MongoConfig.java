package com.marksandspencer.dataextract.configuration;


import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import com.mongodb.ReadPreference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.convert.CustomConversions;
import org.springframework.data.mongodb.MongoDbFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import java.util.Arrays;


@Configuration
@ComponentScan(value = {"com.marksandspencer.utils.enumconverters"})
public class MongoConfig {

    private static final String APPLICATION_NAME = "product-service-dataextract";

    private static final String APPLICATION_NAME_TEST = "product-service-dataextract-test";

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    @Value("${security.azureConn:false}")
    private boolean azureConn;

    @Bean
    @Profile("!acceptancetest")
    public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
        return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions
                .builder()
                .sslEnabled(azureConn)
                .readPreference(ReadPreference.secondaryPreferred())
                .applicationName(APPLICATION_NAME)
                .maxConnectionIdleTime(maxConnectionIdleTimeInMs));
    }

    @Bean
    @Profile("!acceptancetest")
    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
        return new MongoClient(mongoClientURI(databaseConfig));
    }

    @Bean
    @Profile("acceptancetest")
    public MongoClientOptions mongoClientOptions() {
        return MongoClientOptions
                .builder()
                .sslEnabled(azureConn)
                .applicationName(APPLICATION_NAME_TEST)
                .maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
    }

    @Bean
    public MongoTemplate mongoTemplate(MongoDbFactory mongoDbFactory, MongoMappingContext context,
                                       EnumToStringConverter enumToStringConverter) {
        MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDbFactory), context);
        mappingMongoConverter.setCustomConversions(new CustomConversions(CustomConversions.StoreConversions.NONE,
                Arrays.asList(enumToStringConverter, new EnumConverterFactory())));
        MongoTemplate mongoTemplate = new MongoTemplate(mongoDbFactory, mappingMongoConverter);
        mappingMongoConverter.afterPropertiesSet();
        return mongoTemplate;
    }

}


