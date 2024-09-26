package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "productId",
        "deliveryData"
})
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class ProductWithDeliveryData {

    @JsonProperty
    @Id
    private String productId;

    @JsonUnwrapped
    @JsonProperty
    @Field("deliveryData")
    private DeliveryData deliveryData;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public DeliveryData getDeliveryData() {
        return deliveryData;
    }

    public void setDeliveryData(DeliveryData deliveryData) {
        this.deliveryData = deliveryData;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        ProductWithDeliveryData product = (ProductWithDeliveryData) object;

        return new EqualsBuilder()
                .append(productId, product.productId)
                .append(deliveryData, product.deliveryData)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(deliveryData)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Product{"
                + "productId='" + productId + '\''
                + ", supplyChainmethod='" + deliveryData + '\''
                + '}';
    }
}
