package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;

import javax.xml.bind.annotation.XmlType;

/**
 * This class creates the product summary objects to go into the products list.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"productId",
		"productDescription",
        "productType"
		})
@XmlType(propOrder = {
		"productId",
		"productDescription",
        "productType"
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

	public ProductListing() {
	}

    public ProductListing(final String productId, final String productDescription, final String productType) {
        this.productId = productId;
        this.productDescription = productDescription;
        this.productType = productType;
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

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductListing that = (ProductListing) o;

        if (getProductId() != null ? !getProductId().equals(that.getProductId()) : that.getProductId() != null) {
            return false;
        }
        if (getProductDescription() != null ? !getProductDescription().equals(that.getProductDescription()) : that.getProductDescription() != null) {
            return false;
        }
        return getProductType() != null ? getProductType().equals(that.getProductType()) : that.getProductType() == null;
    }

    @Override
    public int hashCode() {
        int result = getProductId() != null ? getProductId().hashCode() : 0;
        result = 31 * result + (getProductDescription() != null ? getProductDescription().hashCode() : 0);
        result = 31 * result + (getProductType() != null ? getProductType().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "ProductListing{"
                + "productId='" + productId + '\''
                + ", productDescription='" + productDescription + '\''
                + ", productType='" + productType + '\''
                + '}';
    }
}
