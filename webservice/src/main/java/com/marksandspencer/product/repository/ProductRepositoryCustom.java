package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.wrappers.response.GroupedProductIds;
import com.marksandspencer.product.domain.wrappers.response.GroupedProductIdsWrapper;

import java.util.List;

public interface ProductRepositoryCustom {
    List<GroupedProductIds> findGroupedProductIdsForAttributeIn(String grouping, String attribute, List<String> values);

    List<GroupedProductIdsWrapper> findGroupedProductIdsByGroupedAttributeForAttributeIn(String grouping, String attribute, List<String> values, String groupedAttribute);
}
