package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.product.domain.ProductPack;

import javax.xml.bind.annotation.XmlType;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "productPack"
})
@JsonRootName(value = "productPack")
@XmlType(propOrder = {
        "productPack"
})
// the below two lines put a wrapper around the json
public class ProductPackList {
    @JsonProperty("productPack")
    private List<ProductPack> productPack;


}
