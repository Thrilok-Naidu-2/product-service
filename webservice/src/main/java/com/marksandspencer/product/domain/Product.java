package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * This class holds the full details of the product objects.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "productDescriptions",
        "productCategory",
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
        "colourDesc",
        "alcoholPercentage",
        "size"
        })
@XmlType(propOrder = {
        "productId",
        "productDescriptions",
        "productCategory",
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
        "colourDesc",
        "alcoholPercentage",
        "size"
        })
@XmlRootElement(name = "product")
/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// This is the annotation for MongoDB
@Document(collection = "#{applicationConfig.getCollectionName()}")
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
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant createdTimestamp;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate createdOn;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate lastChange;

    @JsonProperty(value = "productDescriptions")
    private List<ProductDescription> productDescriptions;

    @JsonProperty
    private Barcodes barcodes;

    @JsonProperty
    private String status;

    @JsonProperty
    private String strokeNumber;

    @JsonProperty
    private String hierarchyLevel8;

    @JsonProperty
    private String colourCode;

    @JsonProperty
    private String colourDesc;

    @JsonProperty
    private String alcoholPercentage;

    @JsonProperty
    private Size size;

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

    public Instant getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(final Instant createdTimestamp) {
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

    @XmlElement(name = "productDescription", type = ProductDescription.class)
    @XmlElementWrapper(name = "productDescriptions")
    public List<ProductDescription> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<ProductDescription> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

    @XmlElement(name = "barcodes", type = Barcodes.class)
    public Barcodes getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(final Barcodes barcodes) {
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

    public Size getSize() {
        return size;
    }

    public void setSize(Size size) {
        this.size = size;
    }

    public String getColourDesc() {
        return colourDesc;
    }

    public void setColourDesc(String colourDesc) {
        this.colourDesc = colourDesc;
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
                .append(productDescriptions, product.productDescriptions)
                .append(barcodes, product.barcodes)
                .append(status, product.status)
                .append(strokeNumber, product.strokeNumber)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourCode, product.colourCode)
                .append(colourDesc, product.colourDesc)
                .append(alcoholPercentage, product.alcoholPercentage)
                .append(size, product.size)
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
                .append(productDescriptions)
                .append(barcodes)
                .append(status)
                .append(strokeNumber)
                .append(hierarchyLevel8)
                .append(colourCode)
                .append(colourDesc)
                .append(alcoholPercentage)
                .append(size)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Product{"
                + "productId='" + productId + '\''
                + ", productDescriptions='" + productDescriptions + '\''
                + ", parentProductId='" + parentProductId + '\''
                + ", productType='" + productType + '\''
                + ", merchandiseCat='" + merchandiseCat + '\''
                + ", productCategory='" + productCategory + '\''
                + ", createdTimestamp=" + createdTimestamp
                + ", createdOn=" + createdOn
                + ", lastChange=" + lastChange
                + ", barcodes='" + barcodes + '\''
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", hierarchyLevel8='" + hierarchyLevel8 + '\''
                + ", colourCode='" + colourCode + '\''
                + ", colourDesc='" + colourDesc + '\''
                + ", alcoholPercentage='" + alcoholPercentage + '\''
                + ", size='" + size + '\''
                + '}';
    }

    /**
     * This class is a specific map in the database and these fields are an enum in the extractor.
     * However to respond in the correct XML format was not working.
     *
     */
    @XmlType(propOrder = {
            "upc",
            "ean13",
            "ean8",
            "shortCode"
            })
    @XmlRootElement(name = "Barcodes")
    public static class Barcodes {

        /**
         * The UPC is set with only 8 digits.
         */
        @JsonProperty(value = "UPC")
        @Field(value = "UPC")
        private String upc;

        /**
         * The EAN13 is set with only 13 digits.
         */
        @JsonProperty(value = "EAN13")
        @Field(value = "EAN13")
        private String ean13;

        @JsonProperty(value = "EAN8")
        @Field(value = "EAN8")
        private String ean8;


        @JsonProperty(value = "SHORTCODE")
        @Field(value = "SHORTCODE")
        private String shortCode;

        @XmlElement(name = "UPC")
        public String getUpc() {
            return upc;
        }

        public void setUpc(final String upc) {
            this.upc = upc;
        }

        @XmlElement(name = "EAN8")
        public String getEan8() {
            return ean8;
        }

        public void setEan8(final String ean8) {
            this.ean8 = ean8;
        }

        @XmlElement(name = "EAN13")
        public String getEan13() {
            return ean13;
        }

        public void setEan13(final String ean13) {
            this.ean13 = ean13;
        }

        @XmlElement(name = "SHORTCODE")
        public String getShortCode() {
            return shortCode;
        }

        public void setShortCode(String shortCode) {
            this.shortCode = shortCode;
        }

        @Override
        public String toString() {
            return "{UPC='" + upc + '\''
                    + ", EAN13='" + ean13 + '\''
                    + ", EAN8='" + ean8 + '\''
                    + ", SHORTCODE='" + shortCode + '\''
                    + '}';
        }

    }

    @XmlType(propOrder = {
            "primarySizeDesc",
            "primarySizeIndex",
            "secondarySizeDesc",
            "secondarySizeIndex"
            })
    @XmlRootElement(name = "size")
    public static class Size {


        @JsonProperty(value = "primarySizeDesc")
        @Field(value = "primarySizeDesc")
        private String primarySizeDesc;

        @JsonProperty(value = "primarySizeIndex")
        @Field(value = "primarySizeIndex")
        private String primarySizeIndex;

        @JsonProperty(value = "secondarySizeDesc")
        @Field(value = "secondarySizeDesc")
        private String secondarySizeDesc;

        @JsonProperty(value = "secondarySizeIndex")
        @Field(value = "secondarySizeIndex")
        private String secondarySizeIndex;

        @XmlElement(name = "primarySizeDesc")
        public String getPrimarySizeDesc() {
            return primarySizeDesc;
        }

        public void setPrimarySizeDesc(String primarySizeDesc) {
            this.primarySizeDesc = primarySizeDesc;
        }

        @XmlElement(name = "primarySizeIndex")
        public String getPrimarySizeIndex() {
            return primarySizeIndex;
        }

        public void setprimarySizeIndex(String primarySizeIndex) {
            this.primarySizeIndex = primarySizeIndex;
        }

        @XmlElement(name = "secondarySizeDesc")
        public String getSecondarySizeDesc() {
            return secondarySizeDesc;
        }

        public void setSecondarySizeDesc(String secondarySizeDesc) {
            this.secondarySizeDesc = secondarySizeDesc;
        }

        @XmlElement(name = "secondarySizeIndex")
        public String getSecondarySizeIndex() {
            return secondarySizeIndex;
        }

        public void setSecondarySizeIndex(String secondarySizeIndex) {
            this.secondarySizeIndex = secondarySizeIndex;
        }

        @Override
        public String toString() {
            return "{primarySizeDesc='" + primarySizeDesc + '\''
                    + ", primarySizeIndex='" + primarySizeIndex + '\''
                    + ", secondarySizeDesc='" + secondarySizeDesc + '\''
                    + ", secondarySizeIndex='" + secondarySizeIndex + '\''
                    + '}';
        }

    }
}
