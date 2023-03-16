package com.marksandspencer.eventgenerator.domain.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.eventgenerator.domain.Version;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;

import java.time.Instant;
import java.util.List;

public class Product {

    @JsonProperty("_id")
    private String id;

    @JsonProperty
    private String productId;

    @JsonProperty("lastUpdatedSource")
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant statusActiveDate;

    @JsonProperty
    private String status;

    @JsonProperty
    private String assortmentListType;

    @JsonProperty
    private List<Version> version;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Instant getStatusActiveDate() {
        return statusActiveDate;
    }

    public void setStatusActiveDate(Instant statusActiveDate) {
        this.statusActiveDate = statusActiveDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(String assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public List<Version> getVersion() {
        return version;
    }

    public void setVersion(List<Version> version) {
        this.version = version;
    }

}
