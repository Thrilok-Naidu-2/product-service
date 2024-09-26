package com.marksandspencer.product.domain.projections;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.product.domain.BillOfMaterial;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "productId",
        "boms"
        })
public class ProductWithBom {

    @JsonProperty
    private String productId;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private List<BillOfMaterial> boms;

    public String getProductId() {
        return productId;
    }

    public List<BillOfMaterial> getBoms() {
        return boms;
    }

    public ProductWithBom(final String productId, final List<BillOfMaterial> boms) {
        this.productId = productId;
        this.boms = boms;
    }
}
