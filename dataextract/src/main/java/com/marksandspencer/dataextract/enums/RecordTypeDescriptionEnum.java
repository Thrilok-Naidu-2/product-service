package com.marksandspencer.dataextract.enums;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum RecordTypeDescriptionEnum {

    COMMODITYCODE("COMMODITYCODE"),
    MEURSINGCODE("MEURSINGCODE"),
    EXCISEDUTY("EXCISEDUTY");

    private final String value;

    private RecordTypeDescriptionEnum(String value) {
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
