package com.marksandspencer.dataextract.domain;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import org.apache.commons.lang3.builder.EqualsBuilder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.dataextract.helper.CustomLocalDateDeserializer;
import com.marksandspencer.dataextract.helper.CustomLocalDateSerializer;
import com.marksandspencer.dataextract.helper.CustomLocalDateTimeDeserializer;
import com.marksandspencer.dataextract.helper.CustomLocalDateTimeSerializer;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//TODO: check compatibility with extractor domain in details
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
        "productRestrictions",
        "productCustomTax",
        "size"
        })
@Document(collection = "Product")
public class Product {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire product object.
     */
    @JsonProperty
    @Id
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
    @JsonSerialize(using = CustomLocalDateTimeSerializer.class)
    @JsonDeserialize(using = CustomLocalDateTimeDeserializer.class)
    private LocalDateTime createdTimestamp;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateSerializer.class)
    @JsonDeserialize(using = CustomLocalDateDeserializer.class)
    private LocalDate createdOn;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateSerializer.class)
    @JsonDeserialize(using = CustomLocalDateDeserializer.class)
    private LocalDate lastChange;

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
    private ProductCustomTax productCustomTax;

    @JsonProperty
    private List<Product.Description> productDescriptions;

    @JsonProperty
    private String alcoholPercentage;

    @JsonProperty
    private ProductRestrictions productRestrictions;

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


    public List<Description> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<Description> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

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

    public ProductCustomTax getProductCustomTax() {
        return productCustomTax;
    }

    public void setProductCustomTax(final ProductCustomTax productCustomTax) {
        this.productCustomTax = productCustomTax;
    }

    public String getAlcoholPercentage() {
        return alcoholPercentage;
    }

    public void setAlcoholPercentage(final String alcoholPercentage) {
        this.alcoholPercentage = alcoholPercentage;
    }

    public ProductRestrictions getProductRestrictions() {
        return productRestrictions;
    }

    public void setProductRestrictions(final ProductRestrictions productRestrictions) {
        this.productRestrictions = productRestrictions;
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
                .append(barcodes, product.barcodes)
                .append(status, product.status)
                .append(strokeNumber, product.strokeNumber)
                .append(hierarchyLevel8, product.hierarchyLevel8)
                .append(colourCode, product.colourCode)
                .append(colourDesc, product.colourDesc)
                .append(productCustomTax, product.productCustomTax)
                .append(productDescriptions, product.productDescriptions)
                .append(alcoholPercentage, product.alcoholPercentage)
                .append(productRestrictions, product.productRestrictions)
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
                .append(barcodes)
                .append(status)
                .append(strokeNumber)
                .append(hierarchyLevel8)
                .append(colourCode)
                .append(colourDesc)
                .append(productCustomTax)
                .append(productDescriptions)
                .append(alcoholPercentage)
                .append(productRestrictions)
                .append(size)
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
                + ", barcodes=" + barcodes
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", hierarchyLevel8='" + hierarchyLevel8 + '\''
                + ", colourCode='" + colourCode + '\''
                + ", colourDesc='" + colourDesc + '\''
                + ", productCustomTax=" + productCustomTax
                + ", productDescriptions=" + productDescriptions
                + ", alcoholPercentage='" + alcoholPercentage + '\''
                + ", productRestrictions=" + productRestrictions + '\''
                + ", size=" + size.toString()
                + '}';
    }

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

        public String getUpc() {
            return upc;
        }


        public void setUpc(final String upc) {
            this.upc = upc;
        }

        public String getEan8() {
            return ean8;
        }

        public void setEan8(String ean8) {
            this.ean8 = ean8;
        }

        public String getEan13() {
            return ean13;
        }

        public void setEan13(final String ean13) {
            this.ean13 = ean13;
        }

        public String getShortCode() {
            return shortCode;
        }

        public void setShortCode(String shortCode) {
            this.shortCode = shortCode;
        }

        @Override
        public String toString() {
            return "{UPC='" + upc + '\''
                    + ", EAN8='" + ean8 + '\''
                    + ", EAN13='" + ean13 + '\''
                    + ", SHORTCODE='" + shortCode + '\''
                    + '}';
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }

            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            final Barcodes barcode = (Barcodes) o;

            return new EqualsBuilder()
                    .append(upc, barcode.upc)
                    .append(ean8, barcode.ean8)
                    .append(ean13, barcode.ean13)
                    .append(shortCode, barcode.shortCode)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(upc)
                    .append(ean8)
                    .append(ean13)
                    .append(shortCode)
                    .toHashCode();
        }
    }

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

        public String getPrimarySizeDesc() {
            return primarySizeDesc;
        }

        public void setPrimarySizeDesc(String primarySizeDesc) {
            this.primarySizeDesc = primarySizeDesc;
        }

        public String getPrimarySizeIndex() {
            return primarySizeIndex;
        }

        public void setPrimarySizeIndex(String primarySizeIndex) {
            this.primarySizeIndex = primarySizeIndex;
        }

        public String getSecondarySizeDesc() {
            return secondarySizeDesc;
        }

        public void setSecondarySizeDesc(String secondarySizeDesc) {
            this.secondarySizeDesc = secondarySizeDesc;
        }

        public String getSecondarySizeIndex() {
            return secondarySizeIndex;
        }

        public void setSecondarySizeIndex(String secondarySizeIndex) {
            this.secondarySizeIndex = secondarySizeIndex;
        }

        @Override
        public String toString() {
            return "{ primarySizeDesc='" + primarySizeDesc + '\''
                    + ", primarySizeIndex='" + primarySizeIndex + '\''
                    + ", secondarySizeDesc='" + secondarySizeDesc + '\''
                    + ", secondarySizeIndex='" + secondarySizeIndex + '\''
                    + '}';
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }

            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            final Size size = (Size) o;

            return new EqualsBuilder()
                    .append(primarySizeDesc, size.primarySizeDesc)
                    .append(primarySizeIndex, size.primarySizeIndex)
                    .append(secondarySizeDesc, size.secondarySizeDesc)
                    .append(secondarySizeIndex, size.secondarySizeIndex)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(primarySizeDesc)
                    .append(primarySizeIndex)
                    .append(secondarySizeDesc)
                    .append(secondarySizeIndex)
                    .toHashCode();
        }
    }

    public static class Description {

        private TextDescType textDescType;

        private String textDesc;

        public TextDescType getTextDescType() {
            return textDescType;
        }

        public void setTextDescType(final TextDescType textDescType) {
            this.textDescType = textDescType;
        }

        public String getTextDesc() {
            return textDesc;
        }

        public void setTextDesc(final String textDesc) {
            this.textDesc = textDesc;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }

            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            final Description description = (Description) o;

            return new EqualsBuilder()
                    .append(textDescType, description.textDescType)
                    .append(textDesc, description.textDesc)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(textDescType)
                    .append(textDesc)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return "Description{"
                    + "textDescType='" + textDescType + '\''
                    + ", textDesc='" + textDesc + '\''
                    + '}';
        }
    }

    public enum TextDescType {
        TILL("TILL_DESCRIPTION"),
        LONG("LONG_DESCRIPTION");


        private String value;

        private static final Map<String, TextDescType> CONSTANTS = new HashMap<String, TextDescType>();

        static {
            for (TextDescType c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        TextDescType(final String value) {
            this.value = value.toUpperCase();
        }

        /**
         * Map the string values of ProductDescription types to the enum.
         *
         * @param value
         * 		string name of the state
         * @return State enum matching the description type
         */
        @JsonCreator
        public static TextDescType fromValue(final String value) {
            final TextDescType constant = CONSTANTS.get(value.toUpperCase());
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

        @Override
        public String toString() {
            return this.value.toUpperCase();
        }

        @JsonValue
        public String value() {
            return this.value.toUpperCase();
        }
    }
}


