package com.marksandspencer.extractor.domain.persistence.referencedata;

import static java.util.Arrays.stream;

public enum ReferenceDataType {

	COLOURS("0"),
	PRIMARY_SIZES("1"),
	SECONDARY_SIZES("2"),
	ATTRIBUTES("3");

	private String code;

	ReferenceDataType(final String code) {
		this.code = code;
	}

	public static ReferenceDataType fromCode(String code) {
		return stream(ReferenceDataType.values()).filter(e -> e.code.equals(code)).findFirst().orElseThrow(() -> new IllegalArgumentException("Could not find enum value to code: " + code));
	}
}
