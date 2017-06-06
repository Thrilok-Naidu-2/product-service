package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.GroupedProductIds;

import java.util.List;

public interface ProductRepositoryCustom {

    List<GroupedProductIds> findProductIdsWithAttributeInGroupsWithOptionalFilter(final String group, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue);

    List<GroupedProductIds> findProductIdsWithAttributeInNestedGroupsWithOptionalFilter(final String topGroup, final String nestedGroup, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue);

}

