package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.marksandspencer.product.domain.ProductListing;
import org.springframework.data.domain.PageImpl;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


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
public class ProductListingList implements GroupListing {

    @JsonProperty("listing")
    private PageImpl<ProductListing> listing;

    public ProductListingList() {
    }

    public ProductListingList(final PageImpl<ProductListing> listing) {
        this.listing = listing;
    }

    public PageImpl<ProductListing> getListing() {
        System.out.println("getListing :" + listing.toString());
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
