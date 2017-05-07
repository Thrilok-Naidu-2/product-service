package com.marksandspencer.extractor.configuration;

import com.marksandspencer.location.service.EventHubService;
import com.mongodb.MongoClientOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

/**
 * Created by c2072347 on 18/04/2017.
 */
@EnableWebMvc
@EnableCaching
@Configuration
public class ApplicationConfig  extends WebMvcConfigurerAdapter {



    @Bean
    public EventHubService eventHubService(@Value("${eventhub.sasKey}") final String sasKey,
                                           @Value("${eventhub.sasKeyName}") final String sasKeyName,
                                           @Value("${eventhub.storageAccountName}") final String storageAccountName,
                                           @Value("${eventhub.storageAccountKey}") final String storageAccountKey,
                                           @Value("${eventhub.nameSpaceName}") final String nameSpaceName,
                                           @Value("${eventhub.eventHubName}") final String eventHubName) {
        return new EventHubService(sasKey, sasKeyName, storageAccountName, storageAccountKey, nameSpaceName, eventHubName);
    }

    @Bean
    @Profile( {"prod"})
    public MongoClientOptions mongoClientOptions() {
        return MongoClientOptions.builder().sslEnabled(true).build();
    }


}
