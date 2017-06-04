package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.GroupedProductIds;

import java.util.List;

public interface ProductRepositoryCustom {

    List<GroupedProductIds> findProductIdsWithAttributeInGroupsWithStrokeFilter(final String group, final String searchAttribute, final List<String> searchValues, final String strokeNumber);

    List<GroupedProductIds> findProductIdsWithAttributeInNestedGroupsWithStrokeFilter(final String topGroup, final String nestedGroup, final String searchAttribute, final List<String> searchValues, final String strokeNumber);

}

