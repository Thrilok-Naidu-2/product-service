package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "Unique identifier of the physical product in the units that stock is accounted for and demand calculated. In MnS a product ID can only have have one TradeItemFormat (i.e. EA, KG, L) Mapping I0016/ArticleHeader/Article/ArticleNo")
    private String productId;



    @JsonProperty
    @Schema(description = "Defines whether the article is foods, ClothingAndHome or both. Used to filter. Mapping I0016/ArticleHeader/AssortmentListType. A = ClothingAndHome, B=Food, C=Outlet")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private String assortmentListType;

    @JsonProperty
    @Schema(description = "Mapping I0016/Header/CreatedTimestamp. Date & time in UTC time zone and in ISO 8601 format. Example: 2017-08-31T10:11:12.345Z")
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private Instant statusActiveDate;



    @JsonProperty
    @Schema(description = "Defines the state in the lifecycle of a product. This is also used to identify if the product can be bought and can be date driven. Mapping I0016/ArticleHeader/Article/CreationStatus")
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
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final ProductStatusEventListing that = (ProductStatusEventListing) object;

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
