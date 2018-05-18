package com.marksandspencer.dataextract.enums;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;


@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum BomUnitQuantityEnum {

	P1("Percent"),
	EA("Each"),
	GR("Gram"),
	ML("Millilitre"),
	POR("Portion"),
	ND(LoggingConstants.STRING_NOT_DEFINED);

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
