package com.marksandspencer.extractor.domain.kafka;

import com.marksandspencer.extractor.domain.ProductEnums;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ProductConstants {

    public static final Map<String, ProductEnums.AssortmentListType> assortmentListTypeMap;

    static {
        final Map<String, ProductEnums.AssortmentListType> assortmentListTypes = new HashMap<>();
        assortmentListTypes.put("A", ProductEnums.AssortmentListType.C_AND_H);
        assortmentListTypes.put("B", ProductEnums.AssortmentListType.FOODS);
        assortmentListTypes.put("C", ProductEnums.AssortmentListType.OUTLET);
        assortmentListTypeMap = Collections.unmodifiableMap(assortmentListTypes);
    }
}