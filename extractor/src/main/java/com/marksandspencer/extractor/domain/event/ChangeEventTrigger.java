package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;

public enum ChangeEventTrigger implements EnumCustomConvertable {
    STATUS("status", false),
    COMMODITY_CODE("customs/commodityCode", false),
    VERSION("version", true),
    SUPPLIERS("suppliers", true),
    BOMS("boms", true),
    NOT_DEFINED(ProductEnums.NOT_DEFINED);

    private String value;
    private boolean isArrayAttribute;

    ChangeEventTrigger(final String value) {
        this.value = value;
    }

    ChangeEventTrigger(final String value, final boolean isArrayAttribute) {
        this.value = value;
        this.isArrayAttribute = isArrayAttribute;
    }

    @JsonCreator
    public static ChangeEventTrigger fromValue(final String value) {
        return EnumMapping.getEnum(ChangeEventTrigger.class, value);
    }

    @Override
    public String toString() {
        return this.value;
    }

    @JsonValue
    public String value() {
        return this.value;
    }

    public boolean isArrayAttribute() {
        return this.isArrayAttribute;
    }

    public String getAttributeKey() {
        StringBuilder fieldPath = new StringBuilder("/").append(this.value);
        if (this.isArrayAttribute) {
            fieldPath.append("/");
        }
        return fieldPath.toString();
    }

    public String getHref() {
        return new StringBuilder("#/").append(this.value).toString();
    }
}
