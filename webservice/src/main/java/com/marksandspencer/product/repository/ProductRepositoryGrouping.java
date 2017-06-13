package com.marksandspencer.product.repository;

import com.marksandspencer.product.domain.Group;
import com.microsoft.azure.documentdb.DocumentClientException;

import java.util.List;

public interface ProductRepositoryGrouping {

    List<Group> findGroupsByGroupingWithAttributeWithOptionalFilterInDatabase(final String group, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) throws DocumentClientException;

    List<Group> findNestedGroupsByGroupingsWithAttributeWithOptionalFilterInDatabase(final String topGroup, final String nestedGroup, final String searchAttribute, final List<String> searchValues, final String filter, final String filterValue) throws DocumentClientException;

}

