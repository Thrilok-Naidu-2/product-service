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
        "supplyChainmethod"
		})
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class Product {

	@JsonProperty
    @Id
	private String productId;

    @JsonProperty
    @Field("outletProduct")
	private String supplyChainmethod;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        Product product = (Product) o;

        return new EqualsBuilder()
                .append(productId, product.productId)
                .append(supplyChainmethod, product.supplyChainmethod)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(supplyChainmethod)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Product{"
                + "productId='" + productId + '\''
                + ", supplyChainmethod='" + supplyChainmethod + '\''
                + '}';
    }
}
