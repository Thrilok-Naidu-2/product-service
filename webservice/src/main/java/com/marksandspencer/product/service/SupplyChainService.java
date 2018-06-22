package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;

public interface SupplyChainService {


	ProductWithDeliveryData getDeliveryDataByProductId(final String productId);

}