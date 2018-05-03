package com.marksandspencer.extractor.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BillOfMaterialEnums {

	public enum BomUnitQuantity {

		P1("Percent"),
		EA("Each"),
		GR("Gram"),
		ML("Millilitre"),
		POR("Portion"),
		ND(LoggingConstants.STRING_NOT_DEFINED);

		private String value;

		private static final Map<String, BomUnitQuantity> CONSTANTS = new HashMap<>();

		static {
			for (BomUnitQuantity c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		BomUnitQuantity(final String value) {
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
		public static BomUnitQuantity fromValue(final String value) {
			final BomUnitQuantity constant = CONSTANTS.get(value);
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
}
