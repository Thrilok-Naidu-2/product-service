package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

/**
 * This class creates the product summary objects to go into the products list.
 */
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
		"productId",
		"productDescriptions",
        "productType",
        "barcodes",
        "strokeNumber",
        "colourCode",
        "assortmentListType",
        "status"
        })
@JsonRootName(value = "listing")
public class ProductListing {

	@JsonProperty
	private String productId;

	@JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	private List<ProductDescription> productDescriptions;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductEnums.ProductType productType;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    // TODO: change this to version/barcodes
    private Product.Barcodes barcodes;

    @JsonProperty
    private String strokeNumber;

    @JsonProperty
    private String colourCode;

    public ProductListing() {
	}

    public ProductListing(final Product product) {
        this.productId = product.getProductId();
        this.productDescriptions = product.getProductDescriptions();
        this.productType = product.getProductType();
        this.barcodes = product.getBarcodes();
        this.strokeNumber = product.getStrokeNumber();
        this.colourCode = product.getColourCode();
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public List<ProductDescription> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<ProductDescription> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

    public ProductEnums.ProductType getProductType() {
        return productType;
    }

    public void setProductType(final ProductEnums.ProductType productType) {
        this.productType = productType;
    }

    public Product.Barcodes getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(final Product.Barcodes barcodes) {
        this.barcodes = barcodes;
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
                .append(productDescriptions, that.productDescriptions)
                .append(productType, that.productType)
                .append(barcodes, that.barcodes)
                .append(strokeNumber, that.strokeNumber)
                .append(colourCode, that.colourCode)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(productDescriptions)
                .append(productType)
                .append(barcodes)
                .append(strokeNumber)
                .append(colourCode)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductListing{"
                + "productId='" + productId + '\''
                + ", productDescriptions='" + productDescriptions + '\''
                + ", productType='" + productType + '\''
                + ", barcodes='" + barcodes + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", colourCode='" + colourCode + '\''
                + '}';
    }
}
