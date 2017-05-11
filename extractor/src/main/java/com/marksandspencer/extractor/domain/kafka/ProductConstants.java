package com.marksandspencer.extractor.domain.kafka;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by c2072347 on 08/05/2017.
 */
public class ProductConstants {

    public static final Map<String, String> statusCodeMap;

    public static final Map<String, String> articleCategoryMap;

    public static final Map<String, String> articleTypeMap;

    static {
        final Map<String, String> statusCodes = new HashMap<String, String>();
        statusCodes.put("04", "Live");
        statusCodes.put("05", "Production");
        statusCodeMap = Collections.unmodifiableMap(statusCodes);

        final Map<String, String> articleCategories = new HashMap<String, String>();
        articleCategories.put("00", "Single article");
        articleCategories.put("01", "Generic article");
        articleCategories.put("02", "Variant");
        articleCategories.put("10", "Sales set");
        articleCategories.put("11", "Prepack");
        articleCategories.put("12", "Display");
        articleCategories.put("20", "Merchandise category article");
        articleCategories.put("21", "Hierarchy Article");
        articleCategories.put("22", "Group Article");
        articleCategories.put("30", "Merchandise category reference article");
        articleCategoryMap = Collections.unmodifiableMap(articleCategories);

        final Map<String, String> articleTypes = new HashMap<String, String>();
        articleTypes.put("Z001", "Fashion");
        articleTypes.put("Z002", "Hard Goods");
        articleTypeMap = Collections.unmodifiableMap(articleTypes);


    }
}
