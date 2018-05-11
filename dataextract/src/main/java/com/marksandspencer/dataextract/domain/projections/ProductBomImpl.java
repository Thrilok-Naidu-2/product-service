package com.marksandspencer.dataextract.domain.projections;

import com.marksandspencer.dataextract.domain.BillOfMaterial;

import java.util.List;

public class ProductBomImpl implements ProductBom {

	private String productId;

	private List<BillOfMaterial> boms;

	@Override
	public List<BillOfMaterial> getBoms() {
		return boms;
	}

	@Override
	public String getProductId() {
		return productId;
	}

	public ProductBomImpl(final String productId, final List<BillOfMaterial> boms) {
		this.productId = productId;
		this.boms = boms;
	}
}
