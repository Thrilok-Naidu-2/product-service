package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.wrappers.response.GroupedProductIds;

import java.util.List;

public interface ProductRepositoryCustom {
    List<GroupedProductIds> findGroupedProductIdsForAttributeIn(String grouping, String attribute, List<String> values);
}
