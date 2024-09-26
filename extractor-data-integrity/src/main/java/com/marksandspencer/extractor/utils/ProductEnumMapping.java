package com.marksandspencer.extractor.utils;

import com.marksandspencer.extractor.domain.enums.ProductCategory;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import org.springframework.stereotype.Component;

import static com.marksandspencer.utils.enumconverters.EnumMapping.putEnumValues;

@Component
public class ProductEnumMapping implements EnumMapping {

    public void initializeEnumValues() {

        putEnumValues(ProductCategory.values());
    }
}
