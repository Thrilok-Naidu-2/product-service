package com.marksandspencer.dataextract.domain.projections;

import com.marksandspencer.dataextract.domain.BillOfMaterial;

import java.util.List;

public class ProductWithBom {

	private String productId;

	private List<BillOfMaterial> boms;

	public List<BillOfMaterial> getBoms() {
		return boms;
	}

	public String getProductId() {
		return productId;
	}

	public ProductWithBom(final String productId, final List<BillOfMaterial> boms) {
		this.productId = productId;
		this.boms = boms;
	}
}
