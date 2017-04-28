package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"listing"
		})
@XmlType(propOrder = {
		"listing"
})
@JsonRootName(value = "products")
// the below two lines put a wrapper around the json
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("products")
@XmlRootElement(name = "products")
public class ProductList {

	@JsonProperty("listing")
	private PageImpl<ProductListing> listing;

	public ProductList() {
	}

	public ProductList(final PageImpl<ProductListing> listing) {
		this.listing = listing;
	}

	public PageImpl<ProductListing> getListing() {
		final List<ProductListing> productListings = listing.getContent();
		System.out.println("getListing :" + productListings.toString());
		return this.listing;
	}


	public void setListing(final PageImpl<ProductListing> listing) {
		this.listing = listing;
	}

	@Override
	public String toString() {
		return "ProductList{"
				+ "listing=" + listing.toString() + this.getListing()
				+ '}';
	}
}
