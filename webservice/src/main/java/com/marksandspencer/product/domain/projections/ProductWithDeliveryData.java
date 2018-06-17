package com.marksandspencer.product.domain.projections;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.marksandspencer.product.domain.DeliveryData;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
		"productId",
		"deliveryData"
				})
public class ProductWithDeliveryData {

	@JsonProperty
	@Id
	@Field(value = "_id")
	private String productId;

	@JsonUnwrapped
	@JsonProperty
	private DeliveryData deliveryData;

	public String getProductId() {
		return productId;
	}

	public void setProductId(String productId) {
		this.productId = productId;
	}

	public DeliveryData getDeliveryData() {
		return deliveryData;
	}

	public void setDeliveryData(DeliveryData deliveryData) {
		this.deliveryData = deliveryData;
	}

	public ProductWithDeliveryData(final String productId, final DeliveryData deliveryData) {
		this.productId = productId;
		this.deliveryData = deliveryData;
	}
}
