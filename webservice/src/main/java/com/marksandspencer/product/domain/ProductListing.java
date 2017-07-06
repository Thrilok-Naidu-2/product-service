package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

/**
 * This class creates the product summary objects to go into the products list.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"productId",
		"productDescriptions",
        "productType",
        "barcodes",
        "strokeNumber",
        "colourCode",
        "size"
        })
@XmlType(propOrder = {
		"productId",
        "productDescriptions",
        "productType",
        "barcodes",
        "strokeNumber",
        "colourCode",
        "size"
		})
@JsonRootName(value = "listing")
//@XmlRootElement(name = "listing")
public class ProductListing {

	@JsonProperty
	private String productId;

	@JsonProperty
	private List<ProductDescription> productDescriptions;

    @JsonProperty
    private String productType;

    @JsonProperty
    private Product.Barcodes barcodes;

    @JsonProperty
    private String strokeNumber;

    @JsonProperty
    private String colourCode;

    @JsonProperty
    private Product.Size size;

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

    @XmlElement(name = "productDescription", type = ProductDescription.class)
    @XmlElementWrapper(name = "productDescriptions")
    public List<ProductDescription> getProductDescriptions() {
        return productDescriptions;
    }

    public void setProductDescriptions(final List<ProductDescription> productDescriptions) {
        this.productDescriptions = productDescriptions;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(final String productType) {
        this.productType = productType;
    }

    @XmlElement(name = "barcodes", type = Product.Barcodes.class)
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

    @XmlElement(name = "size", type = Product.Size.class)
    public Product.Size getSize() {
        return size;
    }

    public void setSize(Product.Size size) {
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

        final ProductListing that = (ProductListing) o;

        return new EqualsBuilder()
                .append(productId, that.productId)
                .append(productDescriptions, that.productDescriptions)
                .append(productType, that.productType)
                .append(barcodes, that.barcodes)
                .append(strokeNumber, that.strokeNumber)
                .append(colourCode, that.colourCode)
                .append(size, that.size)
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
                .append(size)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductListing{"
                + "productId='" + productId + '\''
                + ", productDescriptions='" + productDescriptions.toString() + '\''
                + ", productType='" + productType + '\''
                + ", barcodes='" + barcodes.toString() + '\''
                + ", strokeNumber='" + strokeNumber + '\''
                + ", colourCode='" + colourCode + '\''
                + ", size='" + (size != null ? size.toString() : "") + '\''
                + '}';
    }
}
