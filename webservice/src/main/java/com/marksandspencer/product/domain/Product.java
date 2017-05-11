package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.time.LocalDate;
import java.time.LocalDateTime;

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
        "strokeNumber"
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
        "strokeNumber"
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
    @Field(value = "parentArticleNo")
	private String parentProductId;

	@JsonProperty
    @Field(value = "articleType")
	private String productType;

	@JsonProperty
	private String merchandiseCat;

	@JsonProperty
    @Field(value = "articleCategory")
	private String productCategory;

	@JsonProperty
	private LocalDateTime createdTimestamp;

	@JsonProperty
	private LocalDate createdOn;

	@JsonProperty
	private LocalDate lastChange;

	@JsonProperty
	private String weight;

	@JsonProperty
    @Field(value = "articleDescription")
	private String productDescription;

    @JsonProperty
	private String barcode;

    @JsonProperty
	private String status;

    public String getProductId() {
        return productId;
    }

    @JsonProperty
    @XStreamAlias("strokeNumber")
    private String strokeNumber;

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

    public LocalDateTime getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(final LocalDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(final LocalDate createdOn) {
        this.createdOn = createdOn;
    }

    public LocalDate getLastChange() {
        return lastChange;
    }

    public void setLastChange(final LocalDate lastChange) {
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

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        final Product product = (Product) o;
        
        if (getProductId() != null ? !getProductId().equals(product.getProductId()) : product.getProductId() != null) return false;
        if (getParentProductId() != null ? !getParentProductId().equals(product.getParentProductId()) : product.getParentProductId() != null) return false;
        if (getProductType() != null ? !getProductType().equals(product.getProductType()) : product.getProductType() != null) return false;
        if (getMerchandiseCat() != null ? !getMerchandiseCat().equals(product.getMerchandiseCat()) : product.getMerchandiseCat() != null) return false;
        if (getProductCategory() != null ? !getProductCategory().equals(product.getProductCategory()) : product.getProductCategory() != null) return false;
        if (getCreatedTimestamp() != null ? !getCreatedTimestamp().equals(product.getCreatedTimestamp()) : product.getCreatedTimestamp() != null) return false;
        if (getCreatedOn() != null ? !getCreatedOn().equals(product.getCreatedOn()) : product.getCreatedOn() != null) return false;
        if (getLastChange() != null ? !getLastChange().equals(product.getLastChange()) : product.getLastChange() != null) return false;
        if (getWeight() != null ? !getWeight().equals(product.getWeight()) : product.getWeight() != null) return false;
        if (getProductDescription() != null ? !getProductDescription().equals(product.getProductDescription()) : product.getProductDescription() != null) return false;
        if (getBarcode() != null ? !getBarcode().equals(product.getBarcode()) : product.getBarcode() != null) return false;
        if (getStatus() != null ? !getStatus().equals(product.getStatus()) : product.getStatus() != null) return false;
        return getStrokeNumber() != null ? getStrokeNumber().equals(product.getStrokeNumber()) : product.getStrokeNumber() == null;
    }

    @Override
    public int hashCode() {
        int result = getProductId() != null ? getProductId().hashCode() : 0;
        result = 31 * result + (getParentProductId() != null ? getParentProductId().hashCode() : 0);
        result = 31 * result + (getProductType() != null ? getProductType().hashCode() : 0);
        result = 31 * result + (getMerchandiseCat() != null ? getMerchandiseCat().hashCode() : 0);
        result = 31 * result + (getProductCategory() != null ? getProductCategory().hashCode() : 0);
        result = 31 * result + (getCreatedTimestamp() != null ? getCreatedTimestamp().hashCode() : 0);
        result = 31 * result + (getCreatedOn() != null ? getCreatedOn().hashCode() : 0);
        result = 31 * result + (getLastChange() != null ? getLastChange().hashCode() : 0);
        result = 31 * result + (getWeight() != null ? getWeight().hashCode() : 0);
        result = 31 * result + (getProductDescription() != null ? getProductDescription().hashCode() : 0);
        result = 31 * result + (getBarcode() != null ? getBarcode().hashCode() : 0);
        result = 31 * result + (getStatus() != null ? getStatus().hashCode() : 0);
        result = 31 * result + (getStrokeNumber() != null ? getStrokeNumber().hashCode() : 0);
        return result;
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
                + '}';
    }
}
