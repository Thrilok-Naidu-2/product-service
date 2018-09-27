package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Group;

import java.util.List;

public interface ProductRepositoryGrouping {

    List<Group> findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(final String group, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2);

    List<Group> findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(final String topGroup, final String nestedGroup, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue, final String filter2, final String filterValue2);

}

