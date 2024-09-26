package com.marksandspencer.dataextract.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum RecordTypeDescriptionEnum {

    COMMODITYCODE("CommodityCode"),
    MEURSINGCODE("MeursingCode"),
    EXCISEDUTYCODE("ExciseDutyCode"),
    NOTDEFINED(LoggingConstants.STRING_NOT_DEFINED);


    private final String value;

    private static final Map<String, RecordTypeDescriptionEnum> CONSTANTS = new HashMap<>();

    static {
        for (RecordTypeDescriptionEnum recordTypeDescription : values()) {
            CONSTANTS.put(recordTypeDescription.value, recordTypeDescription);
        }
    }

    private RecordTypeDescriptionEnum(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return this.value;
    }

    @JsonValue
    public String value() {
        return this.value;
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

}
