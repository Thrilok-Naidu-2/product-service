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

	@JsonProperty("boblisting")
	@XmlElement
	private PageImpl<ProductListing> boblisting;

	public ProductList() {
	}

	public ProductList(final PageImpl<ProductListing> listing) {
		this.boblisting = listing;
	}

	public PageImpl<ProductListing> getListing() {
		return boblisting;
	}

	public void setListing(final PageImpl<ProductListing> listing) {
		this.boblisting = listing;
	}

	@Override
	public String toString() {
		return "ProductList{"
				+ "listing=" + boblisting
				+ '}';
	}
}
