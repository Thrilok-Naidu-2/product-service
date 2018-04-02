package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.product.domain.ProductPack;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "productPacks"
        })
@JsonRootName(value = "productPacks")
public class ProductPacksList {

    @JsonProperty("productPacks")
    private List<ProductPack> productPacks;

    public ProductPacksList() {
    }

    public ProductPacksList(List<ProductPack> productPacks) {
        this.productPacks = productPacks;
    }

    public List<ProductPack> getProductPacks() {
        return productPacks;
    }

    public void setProductPacks(List<ProductPack> productPacks) {
        this.productPacks = productPacks;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productPacks", productPacks)
                .toString();
    }
}
