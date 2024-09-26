package com.marksandspencer.extractor.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@EnableMongoAuditing
@Configuration
@ComponentScan(value = {"com.marksandspencer.extractor"})
public class ApplicationConfig {

    private static final String APPLICATION_NAME = "product-service-extractor-status-event";

    private static final String APPLICATION_NAME_TEST = "product-service-extractor-status-event-test";


    /**
     * This is used in the Live Product persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.deletedProductCollectionName}")
    private String deletedProductCollectionName;

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    public String getDeletedProductCollectionName() {
        return deletedProductCollectionName;
    }

    public void setDeletedProductCollectionName(String deletedProductCollectionName) {
        this.deletedProductCollectionName = deletedProductCollectionName;
    }
}
