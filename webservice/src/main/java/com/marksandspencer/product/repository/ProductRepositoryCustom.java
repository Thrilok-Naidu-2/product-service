package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.wrappers.response.GroupedProductIds;
import com.marksandspencer.product.domain.wrappers.response.NestedGroupedProductIds;

import java.util.List;

public interface ProductRepositoryCustom {
    List<GroupedProductIds> findGroupedProductIdsForAttributeIn(String grouping, String attribute, List<String> values);

    List<NestedGroupedProductIds> findGroupedProductIdsByGroupedAttributeForAttributeIn(String grouping, String attribute, List<String> values, String groupedAttribute);
}
