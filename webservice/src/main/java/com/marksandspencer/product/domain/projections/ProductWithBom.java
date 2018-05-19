package com.marksandspencer.product.domain.projections;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.product.domain.BillOfMaterial;

import java.util.List;

@JsonPropertyOrder({
		"productId",
		"boms"
		})
public class ProductWithBom {

	private String productId;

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
