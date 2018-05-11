package com.marksandspencer.dataextract.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum BomUnitQuantityEnum {

	P1("Percent"),
	EA("Each"),
	GR("Gram"),
	ML("Millilitre"),
	POR("Portion"),
	ND(LoggingConstants.STRING_NOT_DEFINED);

	private String value;

	private static final Map<String, BomUnitQuantityEnum> CONSTANTS = new HashMap<>();

	static {
		for (BomUnitQuantityEnum c : values()) {
			CONSTANTS.put(c.value, c);
		}
	}

	BomUnitQuantityEnum(final String value) {
		this.value = value;
	}

	/**
	 * Map the string values of BomUnitQuantity types to the enum.
	 *
	 * @param value
	 * 		string name of the UnitQuantity
	 * @return UnitQuantity enum matching the BomUnitQuantity type
	 */
	@JsonCreator
	public static BomUnitQuantityEnum fromValue(final String value) {
		final BomUnitQuantityEnum constant = CONSTANTS.get(value);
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
