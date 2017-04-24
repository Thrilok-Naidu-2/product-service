package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.HashMap;
import java.util.Map;


/**
 * Created by c2072347 on 07/04/2017.
 */
@JsonPropertyOrder(value =
                {"productId",
                "changedAttributes",
                "eventMessage"})
@JsonClassDescription(value = "eventMetaData")
public class EventMetaData {
    @JsonProperty
    private String productId;

    @JsonProperty
    private String eventMessage;

    @JsonProperty
    private Map changedAttributes = new HashMap();



    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public String getEventMessage() {
        return eventMessage;
    }

    public void setEventMessage(final String eventMessage) {
        this.eventMessage = eventMessage;
    }

    public Map getChangedAttributes() {
        return changedAttributes;
    }

    public void setChangedAttributes(final Map changedAttributes) {
        this.changedAttributes = changedAttributes;
    }
}

