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
		"name",
		"description"
		})
@XmlType(propOrder = {
		"productId",
		"name",
		"description"
		})
@JsonRootName(value = "listing")
//@XmlRootElement(name = "listing")
public class ProductListing {

	@JsonProperty
	private String productId;

	@JsonProperty
	private String name;

	@JsonProperty
	private String description;

	public ProductListing() {
	}

	public ProductListing(final String productId, final String name, final String description) {
		this.productId = productId;
		this.name = name;
		this.description = description;
	}

	public String getProductId() {
		return productId;
	}

	public void setProductId(final String productId) {
		this.productId = productId;
	}

	public String getName() {
		return name;
	}

	public void setName(final String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(final String description) {
		this.description = description;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;

		final ProductListing that = (ProductListing) o;

		if (!productId.equals(that.productId)) return false;
		if (!name.equals(that.name)) return false;
		return description.equals(that.description);
	}

	@Override
	public int hashCode() {
		int result = productId.hashCode();
		result = 31 * result + name.hashCode();
		result = 31 * result + description.hashCode();
		return result;
	}

	@Override
	public String toString() {
		return "ProductListing{"
				+ "productId='" + productId + '\''
				+ ", name='" + name + '\''
				+ ", description='" + description + '\''
				+ '}';
	}
}
