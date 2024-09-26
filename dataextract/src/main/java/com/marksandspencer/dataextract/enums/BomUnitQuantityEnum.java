package com.marksandspencer.dataextract.enums;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;


@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum BomUnitQuantityEnum {

    P1("P1"),
    EA("EA"),
    GR("GR"),
    ML("ML"),
    POR("POR"),
    ND(LoggingConstants.STRING_SHORT_NOT_DEFINED);

    private String value;

    BomUnitQuantityEnum(final String value) {
        this.value = value;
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
