package com.marksandspencer.extractor.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum ChangeTypeEnums {

    UPDATE("UPDATE"),
    INSERT("INSERT"),
    DELETE("DELETE");

    private String value;

    private static final Map<String, ChangeTypeEnums> CONSTANTS = new HashMap<>(3);

    private ChangeTypeEnums(String value) {
        this.value = value;
    }

    @JsonCreator
    public static ChangeTypeEnums fromValue(String value) {
        ChangeTypeEnums constant = (ChangeTypeEnums) CONSTANTS.get(value);
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

    public String toString() {
        return this.value;
    }

    @JsonValue
    public String value() {
        return this.value;
    }

    static {
        ChangeTypeEnums[] var0 = values();
        int var1 = var0.length;

        for (int var2 = 0; var2 < var1; ++var2) {
            ChangeTypeEnums changeTypeEnums = var0[var2];
            CONSTANTS.put(changeTypeEnums.value, changeTypeEnums);
        }
    }
}
