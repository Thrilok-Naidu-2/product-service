package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;

import java.util.List;

public interface SupplyChainService {


    ProductWithDeliveryData getDeliveryDataByProductId(final String productId);

    List<ProductWithDeliveryData> getDeliveryDataListByProductIds(final List<String> productIds);

}