package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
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

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "productId",
        "lastUpdatedSource",
        "status",
        "assortmentListType",
        "version",
        "eventId"
        })
@Document(collection = "#{applicationConfig.getCollectionName()}")
public class ProductStatusEvent {

    @JsonProperty
    @Id
    @Field("_id")
    private String eventId;

    @JsonProperty
    private String productId;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant eventTime;

    @JsonProperty
    private String status;

    @JsonProperty
    private String assortmentListType;

    @JsonProperty
    private List<Version> version;

    private Long count;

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

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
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

    public Long getCount() {
        return count;
    }

    public void setCount(final Long count) {
        this.count = count;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        ProductStatusEvent product = (ProductStatusEvent) o;

        return new EqualsBuilder()
                .append(productId, product.productId)
                .append(eventId, product.eventId)
                .append(lastUpdatedSource, product.lastUpdatedSource)
                .append(eventTime, product.eventTime)
                .append(status, product.status)
                .append(assortmentListType, product.assortmentListType)
                .append(version, product.version)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(eventId)
                .append(lastUpdatedSource)
                .append(eventTime)
                .append(status)
                .append(assortmentListType)
                .append(version)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("eventId", productId)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("eventTime", eventTime)
                .append("status", status)
                .append("assortmentListType", assortmentListType)
                .append("version", version)
                .toString();
    }

}