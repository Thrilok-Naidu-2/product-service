package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.Version.Barcodes;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@JsonPropertyOrder(value =
        {"eventId",
                "eventName",
                "eventType",
                "eventUrl",
                "eventTime",
                "eventMessages"})
@Document(collection = "FailedProductEvents")
public class ProductStatusEvent implements Event {

    @Id
    private String eventId;

    private String eventName;

    private String eventType;

    private String eventUrl;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant eventTime;

    private List<EventMessage> eventMessages;

    public ProductStatusEvent() {
    }

    public ProductStatusEvent(final String eventId, final String eventName, final String eventType, final String eventUrl, final Instant eventTime, final List<EventMessage> eventMessages) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventType = eventType;
        this.eventUrl = eventUrl;
        this.eventTime = eventTime;
        this.eventMessages = eventMessages;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventUrl() {
        return eventUrl;
    }

    public void setEventUrl(String eventUrl) {
        this.eventUrl = eventUrl;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public void setEventTime(Instant eventTime) {
        this.eventTime = eventTime;
    }

    public List<EventMessage> getEventMessages() {
        return eventMessages;
    }

    public void setEventMessages(List<EventMessage> eventMessages) {
        this.eventMessages = eventMessages;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        ProductStatusEvent that = (ProductStatusEvent) object;
        return new EqualsBuilder()
                .append(eventId, that.eventId)
                .append(eventName, that.eventName)
                .append(eventType, that.eventType)
                .append(eventUrl, that.eventUrl)
                .append(eventTime, that.eventTime)
                .append(eventMessages, that.eventMessages)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(eventId)
                .append(eventName)
                .append(eventType)
                .append(eventUrl)
                .append(eventTime)
                .append(eventMessages)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("eventId", eventId)
                .append("eventName", eventName)
                .append("eventType", eventType)
                .append("eventUrl", eventUrl)
                .append("eventTime", eventTime)
                .append("eventMessages", eventMessages)
                .toString();
    }

    public static class EventMessage {

        private String productId;

        private String assortmentListType;

        private String status;

        private List<Version> version;

        @JsonSerialize(using = CustomInstantIsoSerializer.class)
        @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
        private Instant lastUpdatedSource;

        public EventMessage() {
        }

        public String getProductId() {
            return productId;
        }

        public void setProductId(final String productId) {
            this.productId = productId;
        }

        public String getAssortmentListType() {
            return assortmentListType;
        }

        public void setAssortmentListType(final String assortmentListType) {
            this.assortmentListType = assortmentListType;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(final String status) {
            this.status = status;
        }

        public List<Version> getVersion() {
            return version;
        }

        public void setVersion(final List<Version> version) {
            this.version = version;
        }

        public Instant getLastUpdatedSource() {
            return lastUpdatedSource;
        }

        public void setLastUpdatedSource(final Instant lastUpdatedSource) {
            this.lastUpdatedSource = lastUpdatedSource;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            EventMessage that = (EventMessage) object;
            return new EqualsBuilder()
                    .append(productId, that.productId)
                    .append(assortmentListType, that.assortmentListType)
                    .append(status, that.status)
                    .append(version, that.version)
                    .append(lastUpdatedSource, that.lastUpdatedSource)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(productId)
                    .append(assortmentListType)
                    .append(status)
                    .append(version)
                    .append(lastUpdatedSource)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("productId", productId)
                    .append("assortmentListType", assortmentListType)
                    .append("status", status)
                    .append("version", version)
                    .append("lastUpdatedSource", lastUpdatedSource)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class Version {

        private Integer version;

        private Barcodes barcodes;

        public Integer getVersion() {
            return version;
        }

        public void setVersion(final Integer version) {
            this.version = version;
        }

        public Barcodes getBarcodes() {
            return barcodes;
        }

        public void setBarcodes(final Barcodes barcodes) {
            this.barcodes = barcodes;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            Version that = (Version) object;
            return new EqualsBuilder()
                    .append(version, that.version)
                    .append(barcodes, that.barcodes)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(version)
                    .append(barcodes)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("version", version)
                    .append("barcodes", barcodes)
                    .toString();
        }
    }
}