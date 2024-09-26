package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class ProductStatusEvent {

    @JsonIgnore
    @Id
    private String eventId;

    @JsonProperty
    @Schema(description = "Unique identifier of the physical product in the units that stock is accounted for and demand calculated. In MnS a product ID can only have have one TradeItemFormat (i.e. EA, KG, L) Mapping I0016/ArticleHeader/Article/ArticleNo")
    private String productId;

    @JsonProperty
    @Schema(description = "Mapping I0016/Header/CreatedTimestamp. Date & time in UTC time zone and in ISO 8601 format. Example: 2017-08-31T10:11:12.345Z")
    @Field("lastUpdatedSource")
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant statusActiveDate;

    @JsonProperty
    @Schema(description = "Defines the state in the lifecycle of a product. This is also used to identify if the product can be bought and can be date driven. Mapping I0016/ArticleHeader/Article/CreationStatus")
    private String status;

    @JsonProperty
    @Schema(description = "Defines whether the article is foods, Clothing&Home or both. Used to filter. Mapping I0016/ArticleHeader/AssortmentListType. A = C&H, B=Food, C=Outlet")
    private String assortmentListType;

    @JsonProperty
    @Schema(description = "Defines consumable product dimensions, barcode and packaging - where UOM.UoM = Article.BaseUoM. ")
    private List<Version> version;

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

    public Instant getStatusActiveDate() {
        return statusActiveDate;
    }

    public void setStatusActiveDate(final Instant statusActiveDate) {
        this.statusActiveDate = statusActiveDate;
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

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        ProductStatusEvent product = (ProductStatusEvent) object;

        return new EqualsBuilder()
                .append(productId, product.productId)
                .append(eventId, product.eventId)
                .append(statusActiveDate, product.statusActiveDate)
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
                .append(statusActiveDate)
                .append(status)
                .append(assortmentListType)
                .append(version)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("eventId", eventId)
                .append("statusActiveDate", statusActiveDate)
                .append("status", status)
                .append("assortmentListType", assortmentListType)
                .append("version", version)
                .toString();
    }

}