package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * This class holds the full details of the product objects.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "productDescription",
        "productCategory",
        "weight",
        "parentProductId",
        "merchandiseCat",
        "barcode",
        "status",
        "productType",
        "createdTimestamp",
        "createdOn",
        "lastChange",
        "strokeNumber",
        "hierarchyLevel8",
        "colourCode"
        })
@XmlType(propOrder = {
        "productId",
        "productDescription",
        "productCategory",
        "weight",
        "parentProductId",
        "merchandiseCat",
        "barcode",
        "status",
        "productType",
        "createdTimestamp",
        "createdOn",
        "lastChange",
        "strokeNumber",
        "hierarchyLevel8",
        "colourCode"
        })
@XmlRootElement(name = "product")
/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// This is the annotation for MongoDB
@Document(collection = "Product")
public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
    @Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    private String parentProductId;

    @JsonProperty
    private String productType;

    @JsonProperty
    private String merchandiseCat;

    @JsonProperty
    private String productCategory;

    @JsonProperty
    private String createdTimestamp;

    @JsonProperty
    private String createdOn;

    @JsonProperty
    private String lastChange;

    @JsonProperty
    private String weight;

    @JsonProperty
    private String productDescription;

    @JsonProperty
    private String barcode;

    @JsonProperty
    private String status;

    @JsonProperty
    private String strokeNumber;

    @JsonProperty
    private String hierarchyLevel8;

    @JsonProperty
    private String colourCode;

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public String getParentProductId() {
        return parentProductId;
    }

    public void setParentProductId(final String parentProductId) {
        this.parentProductId = parentProductId;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(final String productType) {
        this.productType = productType;
    }

    public String getMerchandiseCat() {
        return merchandiseCat;
    }

    public void setMerchandiseCat(final String merchandiseCat) {
        this.merchandiseCat = merchandiseCat;
    }

    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(final String productCategory) {
        this.productCategory = productCategory;
    }

    public String getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(final String createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public String getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(final String createdOn) {
        this.createdOn = createdOn;
    }

    public String getLastChange() {
        return lastChange;
    }

    public void setLastChange(final String lastChange) {
        this.lastChange = lastChange;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(final String weight) {
        this.weight = weight;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(final String productDescription) {
        this.productDescription = productDescription;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(final String barcode) {
        this.barcode = barcode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public String getStrokeNumber() {
        return strokeNumber;
    }

    public void setStrokeNumber(final String strokeNumber) {
        this.strokeNumber = strokeNumber;
    }

    public String getHierarchyLevel8() {
        return hierarchyLevel8;
    }

    public void setHierarchyLevel8(final String hierarchyLevel8) {
        this.hierarchyLevel8 = hierarchyLevel8;
    }

    public String getColourCode() {
        return colourCode;
    }

    public void setColourCode(final String colourCode) {
        this.colourCode = colourCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final Product product = (Product) o;

        return new EqualsBuilder()
                .append(productId, product.productId)
                .append(parentProductId, product.parentProductId)
                .append(productType, product.productType)
                .append(merchandiseCat, product.merchandiseCat)
                .append(productCategory, product.productCategory)
                .append(createdTimestamp, product.createdTimestamp)
                .append(createdOn, product.createdOn)
                .append(lastChange, product.lastChange)
                .append(weight, product.weight)
                .append(productDescription, product.productDescription)
                .append(barcode, product.barcode)
                .append(status, product.status)
                .append(strokeNumber, product.strokeNumber)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourCode, product.colourCode)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(parentProductId)
                .append(productType)
                .append(merchandiseCat)
                .append(productCategory)
                .append(createdTimestamp)
                .append(createdOn)
                .append(lastChange)
                .append(weight)
                .append(productDescription)
                .append(barcode)
                .append(status)
                .append(strokeNumber)
                .append(hierarchyLevel8)
                .append(colourCode)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Product{"
                + "productId='" + productId + '\''
                + ", parentProductId='" + parentProductId + '\''
                + ", productType='" + productType + '\''
                + ", merchandiseCat='" + merchandiseCat + '\''
                + ", productCategory='" + productCategory + '\''
                + ", createdTimestamp=" + createdTimestamp
                + ", createdOn=" + createdOn
                + ", lastChange=" + lastChange
                + ", weight='" + weight + '\''
                + ", productDescription='" + productDescription + '\''
                + ", barcode='" + barcode + '\''
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", hierarchyLevel8='" + hierarchyLevel8 + '\''
                + ", colourCode='" + colourCode + '\''
                + '}';
    }
}
