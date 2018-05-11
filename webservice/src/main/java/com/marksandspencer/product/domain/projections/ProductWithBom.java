package com.marksandspencer.product.domain.projections;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.product.domain.BillOfMaterial;
import java.util.List;

@JsonPropertyOrder({
		"productId",
		"boms"
		})
public interface ProductWithBom {

	String getProductId();

	List<BillOfMaterial> getBoms();
}
