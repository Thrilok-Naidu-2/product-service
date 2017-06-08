package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Group;

import java.util.List;

public interface ProductRepositoryGrouping {

    List<Group> findGroupsByGroupingWithAttributeWithOptionalFilter(final String group, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue);

    List<Group> findNestedGroupsByGroupingsWithAttributeWithOptionalFilter(final String topGroup, final String nestedGroup, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue);

    List<Group> queryMe();
}

