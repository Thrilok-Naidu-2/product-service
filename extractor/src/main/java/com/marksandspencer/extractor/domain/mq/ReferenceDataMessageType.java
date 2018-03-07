package com.marksandspencer.extractor.domain.mq;

import static java.util.Arrays.stream;

public enum ReferenceDataMessageType {

	COLOURS("0"),
	PRIMARY_SIZES("1"),
	SECONDARY_SIZES("2");

	private String code;

	ReferenceDataMessageType(final String code) {
		this.code = code;
	}

	public static ReferenceDataMessageType fromCode(String code) {
		return stream(ReferenceDataMessageType.values()).filter(e -> e.code.equals(code)).findFirst().orElseThrow(() -> new IllegalArgumentException("Could not find enum value to code: " + code));
	}
}
