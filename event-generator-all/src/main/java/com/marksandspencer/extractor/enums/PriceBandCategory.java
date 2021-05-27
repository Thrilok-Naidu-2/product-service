package com.marksandspencer.extractor.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum PriceBandCategory {
    Z1("Good"),
    Z2("Better"),
    Z3("Best"),
    NOT_DEFINED("NotDefined");


    private final String value;

    PriceBandCategory(String value) {
        this.value = value;
    }

    private static final Map<String, PriceBandCategory> CONSTANTS = new HashMap<>();

    static {
        for (PriceBandCategory c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    @JsonCreator
    public static PriceBandCategory fromValue(String value) {
        PriceBandCategory constant = CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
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

