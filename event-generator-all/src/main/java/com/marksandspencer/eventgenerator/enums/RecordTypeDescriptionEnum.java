package com.marksandspencer.eventgenerator.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;


@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum RecordTypeDescriptionEnum  {

    COMMODITY_CODE("CommodityCode"),
    MEURSING_CODE("MeursingCode"),
    EXCISE_DUTY("ExciseDutyCode"),
    NOT_DEFINED("NotDefined");

    private final String value;

    RecordTypeDescriptionEnum(String value) {
        this.value = value;
    }

    private static final Map<String, RecordTypeDescriptionEnum> CONSTANTS = new HashMap<>();

    static {
        for (RecordTypeDescriptionEnum recordTypeDescriptionEnum : values()) {
            CONSTANTS.put(recordTypeDescriptionEnum.value, recordTypeDescriptionEnum);
        }
    }

    @JsonCreator
    public static RecordTypeDescriptionEnum fromValue(String value) {
        RecordTypeDescriptionEnum constant = CONSTANTS.get(value);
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
