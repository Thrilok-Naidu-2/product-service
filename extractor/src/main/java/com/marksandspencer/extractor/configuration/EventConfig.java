package com.marksandspencer.extractor.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventConfig {

    @Value("${spring.data.mongodb.eventHistoryCollectionName}")
    private String eventHistoryCollectionName;

    public String getEventHistoryCollectionName() {
        return eventHistoryCollectionName;
    }

    public void setEventHistoryCollectionName(final String eventHistoryCollectionName) {
        this.eventHistoryCollectionName = eventHistoryCollectionName;
    }

}
