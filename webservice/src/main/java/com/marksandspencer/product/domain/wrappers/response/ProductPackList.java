package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.marksandspencer.product.domain.ProductPackListing;
import org.springframework.data.domain.PageImpl;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "listing"
        })
@JsonRootName(value = "productPacks")
// the below two lines put a wrapper around the json
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("productPacks")
public class ProductPackList {

    @JsonProperty("listing")
    private PageImpl<ProductPackListing> listing;

    public ProductPackList(PageImpl<ProductPackListing> listing) {
        this.listing = listing;
    }

    public PageImpl<ProductPackListing> getListing() {
        return listing;
    }

    public void setListing(PageImpl<ProductPackListing> listing) {
        this.listing = listing;
    }

    @Override
    public String toString() {
        return "ProductPacks{"
                + "listing=" + listing.toString() + this.getListing()
                + '}';
    }
}
