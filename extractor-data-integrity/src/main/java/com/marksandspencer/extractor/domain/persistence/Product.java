package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.enums.ProductCategory;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.Objects;

/**
 * This class holds the full details of the product objects.
 */
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// This is the annotation for MongoDB
@Document(collection = "#{@applicationConfig.getProductCollectionName()}")
public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */

    @JsonProperty
    private String sourceTransactionId;

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty
    private String status;

    @JsonProperty
    private ProductCategory productCategory;

    @JsonProperty
    private String assortmentListType;

    public String getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(String assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public ProductCategory getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(final ProductCategory productCategory) {
        this.productCategory = productCategory;
    }

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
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
        if (!(object instanceof Product)) {
            return false;
        }
        final Product product = (Product) object;
        return Objects.equals(getSourceTransactionId(), product.getSourceTransactionId())
                && Objects.equals(getProductId(), product.getProductId())
                && Objects.equals(getLastUpdatedSource(), product.getLastUpdatedSource())
                && Objects.equals(getStatus(), product.getStatus())
                && getProductCategory() == product.getProductCategory()
                && getAssortmentListType() == product.getAssortmentListType();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSourceTransactionId(), getProductId(), getLastUpdatedSource(), getStatus(), getProductCategory(), getAssortmentListType());
    }

    @Override
    public String toString() {
        return "Product{"
                + "sourceTransactionId='" + sourceTransactionId + '\''
                + ", productId='" + productId + '\''
                + ", lastUpdatedSource=" + lastUpdatedSource
                + ", status='" + status + '\''
                + ", productCategory=" + productCategory + '\''
                + ", assortmentListType=" + assortmentListType
                + '}';
    }
}
