package com.marksandspencer.dataextract.configuration;


import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.MongoDbFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.CustomConversions;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import java.util.Arrays;


@Configuration
@ComponentScan(value = {"com.marksandspencer.utils.enumconverters"})
public class MongoConfig {

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    @Bean
    @Profile("!acceptancetest")
    public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(true).sslInvalidHostNameAllowed(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
        } else {
            return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(false).sslInvalidHostNameAllowed(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
        }
    }

    @Bean
    @Profile("!acceptancetest")
    public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        return new MongoClient(mongoClientURI(databaseConfig, securityConfig));
    }

    @Bean
    @Profile("acceptancetest")
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return MongoClientOptions.builder().sslEnabled(true).sslInvalidHostNameAllowed(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
        } else {
            return MongoClientOptions.builder().sslEnabled(false).sslInvalidHostNameAllowed(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
        }

    }

    @Bean
    public MongoTemplate mongoTemplate(MongoDbFactory mongoDbFactory, MongoMappingContext context,
                                       EnumToStringConverter enumToStringConverter
    ) {


        MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDbFactory), context);

        mappingMongoConverter.setCustomConversions(new CustomConversions(Arrays.asList(enumToStringConverter, new EnumConverterFactory())));

        MongoTemplate mongoTemplate = new MongoTemplate(mongoDbFactory, mappingMongoConverter);
        mappingMongoConverter.afterPropertiesSet();

        return mongoTemplate;
    }


}


