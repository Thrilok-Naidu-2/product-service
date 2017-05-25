package com.marksandspencer.product.domain;

import java.util.List;

public interface SearchableValues {
    String getSearchAttribute();

    List<String> getSearchValues();
}
