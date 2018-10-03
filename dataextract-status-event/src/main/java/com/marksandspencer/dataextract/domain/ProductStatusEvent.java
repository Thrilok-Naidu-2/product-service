package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@Document(collection = "#{applicationConfig.getCollectionName()}")
public class ProductStatusEvent {

    @JsonIgnore
    @Id
    private String eventId;

    @JsonProperty
    private String productId;

    @JsonProperty
    @Field("lastUpdatedSource")
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant statusActiveDate;

    @JsonIgnore
    private Instant eventTime;

    @JsonProperty
    private String status;

    @JsonProperty
    private String assortmentListType;

    @JsonIgnore
    private boolean firstStatusEvent;

    @JsonProperty
    private List<Version> version;

    public List<Version> getVersion() {
        return version;
    }

    public void setVersion(List<Version> version) {
        this.version = version;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(final String eventId) {
        this.eventId = eventId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public Instant getStatusActiveDate() {
        return statusActiveDate;
    }

    public void setStatusActiveDate(final Instant statusActiveDate) {
        this.statusActiveDate = statusActiveDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public String getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(final String assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public void setEventTime(final Instant eventTime) {
        this.eventTime = eventTime;
    }

    public boolean isFirstStatusEvent() {
        return firstStatusEvent;
    }

    public void setFirstStatusEvent(boolean firstStatusEvent) {
        this.firstStatusEvent = firstStatusEvent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        ProductStatusEvent product = (ProductStatusEvent) o;

        return new EqualsBuilder()
                .append(productId, product.productId)
                .append(eventId, product.eventId)
                .append(statusActiveDate, product.statusActiveDate)
                .append(eventTime, product.eventTime)
                .append(status, product.status)
                .append(assortmentListType, product.assortmentListType)
                .append(version, product.version)
                .append(firstStatusEvent, product.firstStatusEvent)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(eventId)
                .append(statusActiveDate)
                .append(eventTime)
                .append(status)
                .append(assortmentListType)
                .append(version)
                .append(firstStatusEvent)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("eventId", eventId)
                .append("statusActiveDate", statusActiveDate)
                .append("eventTime", eventTime)
                .append("status", status)
                .append("assortmentListType", assortmentListType)
                .append("version", version)
                .append("firstStatusEvent", firstStatusEvent)
                .toString();
    }

}