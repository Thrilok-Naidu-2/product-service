package com.marksandspencer.product.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.product.domain.ProductStatusEvent;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "products"
        })
@JsonRootName(value = "products")
// the below two lines put a wrapper around the json
//@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
//@JsonTypeName("products")
public class ProductStatusEventsList {

    @JsonProperty("products")
    private List<ProductStatusEvent> products;

    public ProductStatusEventsList() {
    }

    public ProductStatusEventsList(final List<ProductStatusEvent> products) {
        this.products = products;
    }

    public List<ProductStatusEvent> getProducts() {
        return products;
    }

    public void setProducts(final List<ProductStatusEvent> products) {
        this.products = products;
    }

    @Override
    public String toString() {
        return "ProductList{"
                + "products=" + products
                + '}';
    }
}
