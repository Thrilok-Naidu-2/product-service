package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlType;

/**
 * This class creates the product summary objects to go into the products list.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"productId",
		"productDescription",
        "productType",
        "barcode",
        "strokeNumber",
        "colourCode"
        })
@XmlType(propOrder = {
		"productId",
		"productDescription",
        "productType",
        "barcode",
        "strokeNumber",
        "colourCode"
		})
@JsonRootName(value = "listing")
//@XmlRootElement(name = "listing")
public class ProductListing {

	@JsonProperty
	private String productId;

	@JsonProperty
	private String productDescription;

    @JsonProperty
    private String productType;

    @JsonProperty
    private String barcode;

    @JsonProperty
    private String strokeNumber;

    @JsonProperty
    private String colourCode;

    public ProductListing() {
	}

    public ProductListing(final Product product) {
        this.productId = product.getProductId();
        this.productDescription = product.getProductDescription();
        this.productType = product.getProductType();
        this.barcode = product.getBarcode();
        this.strokeNumber = product.getStrokeNumber();
        this.colourCode = product.getColourCode();
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(final String productDescription) {
        this.productDescription = productDescription;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(final String productType) {
        this.productType = productType;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(final String barcode) {
        this.barcode = barcode;
    }

    public String getStrokeNumber() {
        return strokeNumber;
    }

    public void setStrokeNumber(final String strokeNumber) {
        this.strokeNumber = strokeNumber;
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

        final ProductListing that = (ProductListing) o;

        return new EqualsBuilder()
                .append(productId, that.productId)
                .append(productDescription, that.productDescription)
                .append(productType, that.productType)
                .append(barcode, that.barcode)
                .append(strokeNumber, that.strokeNumber)
                .append(colourCode, that.colourCode)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(productDescription)
                .append(productType)
                .append(barcode)
                .append(strokeNumber)
                .append(colourCode)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductListing{"
                + "productId='" + productId + '\''
                + ", productDescription='" + productDescription + '\''
                + ", productType='" + productType + '\''
                + ", barcode='" + barcode + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", colourCode='" + colourCode + '\''
                + '}';
    }
}
