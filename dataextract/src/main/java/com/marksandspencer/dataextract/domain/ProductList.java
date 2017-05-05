package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.*;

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
public class ProductList {

	@JsonProperty("listing")
	private List<ProductListing> listing;

	public ProductList() {
	}

	public ProductList(final List<ProductListing> listing) {
		this.listing = listing;
	}

	public List<ProductListing> getListing() {
		return listing;
	}

	public void setListing(final List<ProductListing> listing) {
		this.listing = listing;
	}

	@Override
	public String toString() {
		return "ProductList{"
				+ "listing=" + listing
				+ '}';
	}
}
