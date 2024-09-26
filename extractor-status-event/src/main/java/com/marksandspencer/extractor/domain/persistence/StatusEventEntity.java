package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@Document(collection = "#{@applicationConfig.getCollectionName()}")
@CompoundIndex(def = "{'productId':1, 'status':1}", name = "productId_1_status_1", background = true)
public class StatusEventEntity {

    @JsonProperty
    @Id
    private String eventId;

    @JsonProperty
    @Indexed(name = "productId_1", background = true)
    private String productId;

    @JsonProperty
    @Indexed(name = "assortmentListType_1", background = true)
    private String assortmentListType;

    @JsonProperty
    @Indexed(name = "status_1", background = true)
    private String status;

    @JsonProperty
    private List<Version> version;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant eventTime;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @Indexed(name = "lastUpdatedSource_1", background = true)
    private Instant lastUpdatedSource;

    @JsonProperty
    private String offset;

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(String assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Version> getVersion() {
        return version;
    }

    public void setVersion(List<Version> version) {
        this.version = version;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public void setEventTime(Instant eventTime) {
        this.eventTime = eventTime;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        StatusEventEntity that = (StatusEventEntity) object;

        return new EqualsBuilder()
                .append(eventId, that.eventId)
                .append(productId, that.productId)
                .append(assortmentListType, that.assortmentListType)
                .append(status, that.status)
                .append(version, that.version)
                .append(eventTime, that.eventTime)
                .append(lastUpdatedSource, that.lastUpdatedSource)
                .append(offset, that.offset)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(eventId)
                .append(productId)
                .append(assortmentListType)
                .append(status)
                .append(version)
                .append(eventTime)
                .append(lastUpdatedSource)
                .append(offset)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("eventId", eventId)
                .append("productId", productId)
                .append("assortmentListType", assortmentListType)
                .append("status", status)
                .append("version", version)
                .append("eventTime", eventTime)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("offset", offset)
                .toString();
    }
}
