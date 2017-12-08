package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * Class for the FreshChilled object which is a new view that holds attributes for fresh chilled.
 */
public class FreshChilled {

	@JsonProperty
	private boolean tillcard;

	@JsonProperty
	private boolean typeCode;

	@JsonProperty
	private CatchweightType catchweightType;

	public boolean isTillcard() {
		return tillcard;
	}

	public void setTillcard(final boolean tillcard) {
		this.tillcard = tillcard;
	}

	public boolean isTypeCode() {
		return typeCode;
	}

	public void setTypeCode(final boolean typeCode) {
		this.typeCode = typeCode;
	}

	public CatchweightType getCatchweightType() {
		return catchweightType;
	}

	public void setCatchweightType(final CatchweightType catchweightType) {
		this.catchweightType = catchweightType;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final FreshChilled freshChilled = (FreshChilled) o;

		return new EqualsBuilder()
				.append(tillcard, freshChilled.tillcard)
				.append(typeCode, freshChilled.typeCode)
				.append(catchweightType, freshChilled.catchweightType)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(tillcard)
				.append(typeCode)
				.append(catchweightType)
				.toHashCode();
	}

	@Override
	public String toString() {
		return "FreshChilled{"
				+ "tillcard='" + tillcard + '\''
				+ "typeCode='" + typeCode + '\''
				+ "catchweightType='" + catchweightType + '\''
				+ '}';
	}

	public enum CatchweightType {
		CATCHWEIGHT("Catchweight"),
		LOOSE_ITEM("LooseItem"),
		LOOSE_WEIGHED("LooseWeighed"),
		SLICED("Sliced"),
		NOT_DEFINED("NotDefined");

		private String value;

		private static final Map<String, FreshChilled.CatchweightType> CONSTANTS = new HashMap<String, FreshChilled.CatchweightType>();

		static {
			for (FreshChilled.CatchweightType c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		CatchweightType(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of CatchweightType types to the enum.
		 *
		 * @param value
		 * 		string name of the catchweightType
		 * @return enum matching the CatchweightType catchweightType
		 */
		@JsonCreator
		public static FreshChilled.CatchweightType fromValue(final String value) {
			final FreshChilled.CatchweightType constant = CONSTANTS.get(value);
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

