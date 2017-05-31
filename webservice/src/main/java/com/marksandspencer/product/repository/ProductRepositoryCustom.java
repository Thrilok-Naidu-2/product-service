package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.wrappers.response.UnnamedGroupedProductId;

import java.util.List;

public interface ProductRepositoryCustom {
    List<UnnamedGroupedProductId> findGroupedProductIdsForAttributeIn(String grouping, String attribute, List<String> values);
}
