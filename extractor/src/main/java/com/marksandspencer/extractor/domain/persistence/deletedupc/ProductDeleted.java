package com.marksandspencer.extractor.domain.persistence.deletedupc;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

// This annotation says to save these variables only if the are not empty
// This means not empty string and not null
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "productId",
        "messageId",
        "sourceTransactionId",
        "offset",
        "lastActiveOffset",
        "partition",
        "lastActivePartition",
        "lastActiveDate",
        "lastUpdated",
        "lastUpdatedSource",
        "status",
        "assortmentListType",
        "version"
        })
// This is the annotation for MongoDB
@Document(collection = "#{@applicationConfig.getProductDeletedCollectionName()}")
public class ProductDeleted {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object. It has attributes needed to capture the Deleted product information
     */
    @JsonProperty
    @Id
    private String productId;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String sourceTransactionId;

    @JsonProperty
    private String offset;

    @JsonProperty
    private String lastActiveOffset;

    @JsonProperty
    private String partition;

    @JsonProperty
    private String lastActivePartition;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastActiveDate;

    @JsonProperty
    @LastModifiedDate
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @Indexed(name = "lastUpdatedSource_1", background = true)
    private Instant lastUpdatedSource;

    @JsonProperty
    private String status;

    @JsonProperty
    private ProductEnums.AssortmentListType assortmentListType;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<ProductDeletedVersion> version;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    public String getLastActiveOffset() {
        return lastActiveOffset;
    }

    public void setLastActiveOffset(String lastActiveOffset) {
        this.lastActiveOffset = lastActiveOffset;
    }

    public String getPartition() {
        return partition;
    }

    public void setPartition(String partition) {
        this.partition = partition;
    }

    public String getLastActivePartition() {
        return lastActivePartition;
    }

    public void setLastActivePartition(String lastActivePartition) {
        this.lastActivePartition = lastActivePartition;
    }

    public Instant getLastActiveDate() {
        return lastActiveDate;
    }

    public void setLastActiveDate(Instant lastActiveDate) {
        this.lastActiveDate = lastActiveDate;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ProductEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(ProductEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public List<ProductDeletedVersion> getVersion() {
        return version;
    }

    public void setVersion(List<ProductDeletedVersion> version) {
        this.version = version;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        ProductDeleted product = (ProductDeleted) object;

        return new EqualsBuilder()
                .append(productId, product.productId)
                .append(messageId, product.messageId)
                .append(sourceTransactionId, product.sourceTransactionId)
                .append(offset, product.offset)
                .append(lastActiveOffset, product.lastActiveOffset)
                .append(partition, product.partition)
                .append(lastActivePartition, product.lastActivePartition)
                .append(lastActiveDate, product.lastActiveDate)
                .append(lastUpdatedSource, product.lastUpdatedSource)
                .append(status, product.status)
                .append(assortmentListType, product.assortmentListType)
                .append(version, product.version)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(messageId)
                .append(sourceTransactionId)
                .append(offset)
                .append(lastActiveOffset)
                .append(partition)
                .append(lastActivePartition)
                .append(lastActiveDate)
                .append(lastUpdatedSource)
                .append(status)
                .append(assortmentListType)
                .append(version)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("messageId", messageId)
                .append("sourceTransactionId", sourceTransactionId)
                .append("offset", offset)
                .append("lastActiveOffset", lastActiveOffset)
                .append("partition", partition)
                .append("lastActivePartition", lastActivePartition)
                .append("lastActiveDate", lastActiveDate)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("status", status)
                .append("assortmentListType", assortmentListType)
                .append("version", version)
                .toString();
    }
}
