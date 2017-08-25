package com.marksandspencer.extractor.domain.kafka;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductConstants {

    public static final Map<String, String> statusCodeMap;

    public static final Map<String, String> productCategoryMap;

    public static final Map<String, String> productTypeMap;

    public static final List<String> STATUS_CODES_AVAILABLE = new ArrayList<>(Arrays.asList("03", "04", "05", "06", "07"));

    static {
        final Map<String, String> statusCodes = new HashMap<>();
        statusCodes.put("03", "03");
        statusCodes.put("04", "Live");
        statusCodes.put("05", "Production");
        statusCodes.put("06", "06");
        statusCodes.put("07", "07");
        statusCodeMap = Collections.unmodifiableMap(statusCodes);

        final Map<String, String> productCategories = new HashMap<String, String>();
        productCategories.put("00", "Single article");
        productCategories.put("01", "Generic article");
        productCategories.put("02", "Variant");
        productCategories.put("10", "Sales set");
        productCategories.put("11", "Prepack");
        productCategories.put("12", "Display");
        productCategories.put("20", "Merchandise category article");
        productCategories.put("21", "Hierarchy Article");
        productCategories.put("22", "Group Article");
        productCategories.put("30", "Merchandise category reference article");
        productCategoryMap = Collections.unmodifiableMap(productCategories);

        final Map<String, String> productTypes = new HashMap<>();
        productTypes.put("Z001", "Fashion");
        productTypes.put("Z002", "Hard Goods");
        productTypeMap = Collections.unmodifiableMap(productTypes);



    }
}

/* For INFO Barcode Cats
	Z1         GM UPCs

	Z2         Food UPC

	Z3         Food Short Code

	Z4         M&S EAN 13

	Z5         M&S EAN 13

	Z6         Manufacturer EAN 13

	Z7         Manufacturer EAN 13

	Z8         Manufacturer EAN 13

	Z9         Department UPCs

	ZA        GM Additional UPCs

	ZB         Manufacturer EAN 8

	ZC        Manufacturer EAN 8

	ZD        Manufacturer UPC- A

	ZE         Manufacturer EAN 13
	 */
