package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;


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
        "alcoholPercentage",
        "size"
        })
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


    public List<ProductDescription> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<ProductDescription> productDescriptions) {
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
                + ", barcodes='" + barcodes.toString() + '\''
                + ", status='" + status + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", hierarchyLevel8='" + hierarchyLevel8 + '\''
                + ", colourCode='" + colourCode + '\''
                + ", alcoholPercentage='" + alcoholPercentage + '\''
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
                    .append(ean13, barcode.ean13)
                    .append(ean8, barcode.ean8)
                    .append(shortCode, barcode.shortCode)
                    .isEquals();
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

        public String getprimarySizeDesc() {
            return primarySizeDesc;
        }

        public void setprimarySizeDesc(String primarySizeDesc) {
            this.primarySizeDesc = primarySizeDesc;
        }

        public String getprimarySizeIndex() {
            return primarySizeIndex;
        }

        public void setprimarySizeIndex(String primarySizeIndex) {
            this.primarySizeIndex = primarySizeIndex;
        }

        public String getsecondarySizeDesc() {
            return secondarySizeDesc;
        }

        public void setsecondarySizeDesc(String secondarySizeDesc) {
            this.secondarySizeDesc = secondarySizeDesc;
        }

        public String getsecondarySizeIndex() {
            return secondarySizeIndex;
        }

        public void setsecondarySizeIndex(String secondarySizeIndex) {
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

    }
}


