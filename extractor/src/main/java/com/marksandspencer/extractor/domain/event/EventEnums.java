package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum EventEnums {
    PRODUCT_C_AND_H("ProductClothingAndHome"),
    PRODUCT_FOODS("ProductFoods"),
    PRODUCT_UPC_DELETE_EVENT("ProductUpcDeleted"),
    PRODUCT_DELETE_EVENT("ProductDeleted"),
    PRODUCT_COLOUR_DELTA("ProductColourDelta"),
    PRODUCT_PRIMARY_SIZE_DELTA("ProductPrimarySizeDelta"),
    PRODUCT_SECONDARY_SIZE_DELTA("ProductSecondarySizeDelta"),
    NOT_DEFINED("NotDefined");

    private String value;

    private static final Map<String, EventEnums> CONSTANTS = new HashMap<String, EventEnums>(3);

    static {
        for (EventEnums eventEnum : values()) {
            CONSTANTS.put(eventEnum.value, eventEnum);
        }
    }

    EventEnums(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of ProductType types to the enum.
     *
     * @param value
     *         string name of the state
     * @return State enum matching the ProductType type
     */
    @JsonCreator
    public static EventEnums fromValue(final String value) {
        final EventEnums constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

    @Override
    public String toString() {
        return this.value;
    }

    @JsonValue
    public String value() {
        return this.value;
    }
}