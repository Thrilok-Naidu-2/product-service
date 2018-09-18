package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProductEnums {

	public static final String NOT_DEFINED = "NotDefined";


	public enum AssortmentListType {
		C_AND_H("ClothingAndHome"),
		FOODS("Foods"),
		OUTLET("Outlet"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, AssortmentListType> CONSTANTS = new HashMap<String, AssortmentListType>(4);

		static {
			for (AssortmentListType c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		AssortmentListType(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of ProductType types to the enum.
		 *
		 * @param value
		 * 		string name of the state
		 * @return State enum matching the ProductType type
		 */
		@JsonCreator
		public static AssortmentListType fromValue(final String value) {
			final AssortmentListType constant = CONSTANTS.get(value);
			if (constant == null) {
				throw new IllegalArgumentException(value);
			} else {
				return constant;
			}
		}

		@Override
		public String toString() {
			return this.value;
		}

		@JsonValue
		public String value() {
			return this.value;
		}
	}

	public enum SeasonCode {
		SP("Spring"),
		SU("Summer"),
		AU("Autumn"),
		WI("Winter"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, SeasonCode> CONSTANTS = new HashMap<String, SeasonCode>(5);

		static {
			for (SeasonCode c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		SeasonCode(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of SeasonCode to the enum.
		 *
		 * @param value
		 * 		string name of the SeasonCode
		 * @return State enum matching the SeasonCode
		 */
		@JsonCreator
		public static SeasonCode fromValue(final String value) {
			final SeasonCode constant = CONSTANTS.get(value);
			if (constant == null) {
				throw new IllegalArgumentException(value);
			} else {
				return constant;
			}
		}

		@Override
		public String toString() {
			return this.value;
		}

		@JsonValue
		public String value() {
			return this.value;
		}
	}

}
