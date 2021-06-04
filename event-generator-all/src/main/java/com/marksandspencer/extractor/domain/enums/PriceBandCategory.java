package com.marksandspencer.extractor.domain.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public enum PriceBandCategory {
    Z1("Good"),
    Z2("Better"),
    Z3("Best"),
    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

    private String value;


    PriceBandCategory(final String value) {
        this.value = value;
    }

    private static final Map<String, PriceBandCategory> CONSTANTS = new HashMap<String, PriceBandCategory>();

    static {
        for (PriceBandCategory c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    /**
     * Map the string values of ProductType types to the enum.
     *
     * @param value
     * 		string name of the state
     * @return State enum matching the ProductType type
     */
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
