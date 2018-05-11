package com.marksandspencer.dataextract.domain.projections;

import com.marksandspencer.dataextract.domain.BillOfMaterial;

import java.util.List;

public interface ProductBom {
	List<BillOfMaterial> getBoms();
	String getProductId();
}
