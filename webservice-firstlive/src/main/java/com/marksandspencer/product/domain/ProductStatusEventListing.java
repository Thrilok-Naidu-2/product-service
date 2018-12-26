package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;

/**
 * This class creates the product summary objects to go into the products list.
 */
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
		"productId",
        "statusActiveDate",

        "assortmentListType",
        "status"
        })
@JsonRootName(value = "listing")
public class ProductStatusEventListing {

	@JsonProperty
	private String productId;



    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private String assortmentListType;

    @JsonProperty
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Instant statusActiveDate;



    @JsonProperty
    private String status;

    public ProductStatusEventListing() {
	}

    public ProductStatusEventListing(final ProductStatusEvent productStatusEvent) {
        this.productId = productStatusEvent.getProductId();
        this.assortmentListType = productStatusEvent.getAssortmentListType();
        this.status = productStatusEvent.getStatus();
        this.statusActiveDate = productStatusEvent.getStatusActiveDate();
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

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductStatusEventListing that = (ProductStatusEventListing) o;

        return new EqualsBuilder()
                .append(productId, that.productId)
                .append(assortmentListType, that.assortmentListType)
                .append(status, that.status)
                .append(statusActiveDate, that.statusActiveDate)

                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(assortmentListType)
                .append(status)
                .append(statusActiveDate)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductListing{"
                + "productId='" + productId + '\''
                + ", assortmentListType='" + assortmentListType + '\''
                + ", status='" + status + '\''
                + ", statusActiveDate='" + statusActiveDate + '\''
                + '}';
    }
}
