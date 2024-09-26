package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "supplyChainmethod",
        "status"
        })
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class Product {

    @JsonProperty
    @Id
    private String productId;

    @JsonProperty
    @Field("outletProduct")
    private String supplyChainmethod;

    @JsonProperty
    @Field("status")
    private String status;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getSupplyChainmethod() {
        return supplyChainmethod;
    }

    public void setSupplyChainmethod(String supplyChainmethod) {
        this.supplyChainmethod = supplyChainmethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        Product product = (Product) object;

        return new EqualsBuilder()
                .append(productId, product.productId)
                .append(supplyChainmethod, product.supplyChainmethod)
                .append(status, product.status)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(supplyChainmethod)
                .append(status)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Product{"
                + "productId='" + productId + '\''
                + ", supplyChainmethod='" + supplyChainmethod + '\''
                + ", status='" + status + '\''
                + '}';
    }
}
