package com.marksandspencer.product.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "products"
        })
@JsonRootName(value = "products")
@XmlRootElement(name = "products")
public class ProductWithDeliveryDataList {

    @JsonProperty(value = "products")
    List<ProductWithDeliveryData> deliveryDataList;

    public ProductWithDeliveryDataList(final List<ProductWithDeliveryData> deliveryDataList) {
        this.deliveryDataList = deliveryDataList;
    }

    @XmlElement(name = "product")
    public List<ProductWithDeliveryData> getDeliveryDataList() {
        return deliveryDataList;
    }

    public void setDeliveryDataList(List<ProductWithDeliveryData> deliveryDataList) {
        this.deliveryDataList = deliveryDataList;
    }

    @Override
    public String toString() {
        return "ProductWithDeliveryDataList{"
                + "deliveryDataList="
                + deliveryDataList
                + '}';
    }
}
