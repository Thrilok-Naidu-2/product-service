package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Created by c2072347 on 18/04/2017.
 */
@JsonPropertyOrder(value =
        {"eventType" ,
                "eventTime" ,
                "eventHash" ,
                "eventMetaData" ,
                "url"
        })
public class ProductUpdateEvent {


    @JsonProperty
    private String eventType;

    @JsonProperty
    private String eventTime;

    @JsonProperty
    private String eventHash;

    @JsonProperty
    private String url;

    @JsonProperty
    private EventMetaData eventMetaData;

    public String getEventType() {
        return eventType;
    }

    public void setEventType(final String eventType) {
        this.eventType = eventType;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(final String eventTime) {
        this.eventTime = eventTime;
    }

    public String getEventHash() {
        return eventHash;
    }

    public void setEventHash(final String eventHash) {
        this.eventHash = eventHash;
    }


    public EventMetaData getEventMetaData() {
        return eventMetaData;
    }

    public void setEventMetaData(final EventMetaData eventMetaData) {
        this.eventMetaData = eventMetaData;
    }


    public String getUrl() {
        return url;
    }

    public void setUrl(final String url) {
        this.url = url;
    }
}
