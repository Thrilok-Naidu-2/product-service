package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.wrappers.response.GroupedProductIds;

import java.util.List;

public interface ProductRepositoryCustom {

    List<GroupedProductIds> findProductIdsWithAttributeInGroups(final String group, final String filterAttribute, final List<String> filterValues);

    List<GroupedProductIds> findProductIdsWithAttributeInNestedGroups(final String topGroup, final String nestedGroup, final String filterAttribute, final List<String> filterValues);

}

