package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@Document(collection = "#{@applicationConfig.getDeletedProductFirstliveCollectionName()}")
public class DeletedFirstliveProduct {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    private String status;

    @JsonProperty
    private Instant lastUpdated;

    public Instant getLastUpdatedSource() {
        return lastUpdated;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdated = lastUpdatedSource;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
