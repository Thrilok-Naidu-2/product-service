package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.marksandspencer.product.domain.Product;

import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"listing"
		})
@JsonRootName(value = "products")
// the below two lines put a wrapper around the json
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("products")
@XmlRootElement(name = "products")
public class ProductsList {

	@JsonProperty("listing")
	private List<Product> listing;

	public ProductsList() {
	}

	public ProductsList(final List<Product> listing) {
		this.listing = listing;
	}

	public List<Product> getListing() {
		return listing;
	}

	public void setListing(final List<Product> listing) {
		this.listing = listing;
	}

	@Override
	public String toString() {
		return "ProductList{"
				+ "listing=" + listing
				+ '}';
	}
}
