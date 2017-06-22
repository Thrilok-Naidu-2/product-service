package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

/**
 * This class holds the full details of the product objects.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "productDescriptions",
        "productCategory",
        "weight",
        "parentProductId",
        "merchandiseCat",
        "barcodes",
        "status",
        "productType",
        "createdTimestamp",
        "createdOn",
        "lastChange",
        "strokeNumber",
        "hierarchyLevel8",
        "colourCode",
        "alcoholPercentage"
        })
@XmlType(propOrder = {
        "productId",
        "productDescriptions",
        "productCategory",
        "weight",
        "parentProductId",
        "merchandiseCat",
        "barcodes",
        "status",
        "productType",
        "createdTimestamp",
        "createdOn",
        "lastChange",
        "strokeNumber",
        "hierarchyLevel8",
        "colourCode",
        "alcoholPercentage"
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

    @JsonProperty(value = "productDescriptions")
    private List<ProductDescription> productDescriptions;

    @JsonProperty
    private List<String> barcodes;

    @JsonProperty
    private String status;

    @JsonProperty
    private String strokeNumber;

    @JsonProperty
    private String hierarchyLevel8;

    @JsonProperty
    private String colourCode;

    @JsonProperty
    private String alcoholPercentage;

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

    @XmlElement(name = "productDescription", type = ProductDescription.class)
    @XmlElementWrapper(name = "productDescriptions")
    public List<ProductDescription> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<ProductDescription> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

    @XmlElement(name = "barcode", type = String.class)
    @XmlElementWrapper(name = "barcodes")
    public List<String> getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(final List<String> barcodes) {
        this.barcodes = barcodes;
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

    public String getAlcoholPercentage() {
        return alcoholPercentage;
    }

    public void setAlcoholPercentage(final String alcoholPercentage) {
        this.alcoholPercentage = alcoholPercentage;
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
                .append(productDescriptions, product.productDescriptions)
                .append(barcodes, product.barcodes)
                .append(status, product.status)
                .append(strokeNumber, product.strokeNumber)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourCode, product.colourCode)
                .append(alcoholPercentage, product.alcoholPercentage)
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
                .append(productDescriptions)
                .append(barcodes)
                .append(status)
                .append(strokeNumber)
                .append(hierarchyLevel8)
                .append(colourCode)
                .append(alcoholPercentage)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Product{"
                + "productId='" + productId + '\''
                + ", productDescriptions='" + productDescriptions.toString() + '\''
                + ", parentProductId='" + parentProductId + '\''
                + ", productType='" + productType + '\''
                + ", merchandiseCat='" + merchandiseCat + '\''
                + ", productCategory='" + productCategory + '\''
                + ", createdTimestamp=" + createdTimestamp
                + ", createdOn=" + createdOn
                + ", lastChange=" + lastChange
                + ", weight='" + weight + '\''
                + ", barcodes='" + barcodes.toString() + '\''
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", hierarchyLevel8='" + hierarchyLevel8 + '\''
                + ", colourCode='" + colourCode + '\''
                + ", alcoholPercentage='" + alcoholPercentage + '\''
                + '}';
    }

}
