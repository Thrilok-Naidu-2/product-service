package com.marksandspencer.extractor.domain.persistence.referencedata;

import static java.util.Arrays.stream;

public enum ReferenceDataType {

    COLOUR("0"),
    PRIMARY_SIZE("1"),
    SECONDARY_SIZE("2"),
    FLEXIBLE_ATTRIBUTE("3");

    private String code;

    ReferenceDataType(final String code) {
        this.code = code;
    }

    public static ReferenceDataType fromCode(String code) {
        return stream(ReferenceDataType.values()).filter(e -> e.code.equals(code)).findFirst().orElseThrow(() -> new IllegalArgumentException("Could not find enum value to code: " + code));
    }

    public String getcode() {
        return code;
    }

}
