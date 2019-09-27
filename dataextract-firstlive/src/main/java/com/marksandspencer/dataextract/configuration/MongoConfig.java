package com.marksandspencer.dataextract.configuration;


import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import com.mongodb.ReadPreference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class MongoConfig {

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    public static final String APPLICATION_NAME = "product-service-dataextract-firstlive";

    @Bean
    @Profile("!acceptancetest")
    public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(true).readPreference(ReadPreference.secondaryPreferred()).applicationName(APPLICATION_NAME).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
        } else {
            return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(false).readPreference(ReadPreference.secondaryPreferred()).applicationName(APPLICATION_NAME).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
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
            return MongoClientOptions.builder().sslEnabled(true).applicationName(APPLICATION_NAME).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
        } else {
            return MongoClientOptions.builder().sslEnabled(false).applicationName(APPLICATION_NAME).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
        }

    }

}

