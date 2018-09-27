package com.marksandspencer.extractor.domain.kafka;

import com.marksandspencer.extractor.domain.persistence.ProductEnums;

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

    public static final String UoM_POR = "POR";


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