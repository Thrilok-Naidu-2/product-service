package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;


import javax.xml.bind.annotation.XmlType;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "productPack"
})
@JsonRootName(value = "productPack")

// the below two lines put a wrapper around the json
public class ProductPackList {
    @JsonProperty("productPack")
    private List<ProductPack> productPack;

    public ProductPackList(List<ProductPackList> productPack) {
        this.productPack = productPack;
    }

    public List<ProductPack> getProductPack() {
        return productPack;
    }

    public void setProductPack(List<ProductPack> productPack) {
        this.productPack = productPack;
    }
}
