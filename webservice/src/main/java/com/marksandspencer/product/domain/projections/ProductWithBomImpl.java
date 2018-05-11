package com.marksandspencer.product.domain.projections;

import com.marksandspencer.product.domain.BillOfMaterial;

import java.util.List;

public class ProductWithBomImpl implements ProductWithBom {

	private String productId;

	private List<BillOfMaterial> boms;

	@Override
	public String getProductId() {
		return productId;
	}

	@Override
	public List<BillOfMaterial> getBoms() {
		return boms;
	}

	public ProductWithBomImpl(final String productId, final List<BillOfMaterial> boms) {
		this.productId = productId;
		this.boms = boms;
	}
}
