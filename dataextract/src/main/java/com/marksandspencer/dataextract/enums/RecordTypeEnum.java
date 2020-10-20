package com.marksandspencer.dataextract.enums;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum RecordTypeEnum {

    TARIFF_01("TARIFF01"),
    TARIFF_02("TARIFF02"),
    TARIFF_03("TARIFF03");

    private final String value;


    private RecordTypeEnum(String value) {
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
