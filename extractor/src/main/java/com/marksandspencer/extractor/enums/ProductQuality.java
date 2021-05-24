package com.marksandspencer.extractor.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumMapping;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum ProductQuality {
    Z1("Good"),
    Z2("Better"),
    Z3("Best"),
    NOT_DEFINED("NotDefined");

    private String value;


    ProductQuality(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of HazardousMaterialNumber types to the enum.
     *
     * @param value
     * 		string name of the HazardousMaterialNumber
     * @return HazardousMaterialNumberDescription enum matching the HazardousMaterialNumber type
     */
    @JsonCreator
    public static ProductQuality fromValue(final String value) {
        return EnumMapping.getEnum(ProductQuality.class, value);
    }

    public static Object get(String articleCategory) {
        return null;
    }

    @JsonValue
    public String value() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}

