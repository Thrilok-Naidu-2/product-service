package com.marksandspencer.product.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.marksandspencer.product.domain.ProductStatusEventListing;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.springframework.data.domain.PageImpl;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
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
public class ProductStatusEventList {

    @JsonProperty("listing")
    private PageImpl<ProductStatusEventListing> listing;

    public ProductStatusEventList() {
    }

    public ProductStatusEventList(final PageImpl<ProductStatusEventListing> listing) {
        this.listing = listing;
    }

    public PageImpl<ProductStatusEventListing> getListing() {
        final List<ProductStatusEventListing> productListings = listing.getContent();
        return this.listing;
    }


    public void setListing(final PageImpl<ProductStatusEventListing> listing) {
        this.listing = listing;
    }

    @Override
    public String toString() {
        return "ProductStatusEventListing{"
                + "listing=" + listing.toString() + this.getListing()
                + '}';
    }
}
