package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.HashMap;
import java.util.Map;

@XmlType(propOrder = {
		"textDescType",
		"textDesc"
		})
@XmlRootElement(name = "productDescription")
public class ProductDescription {

	private TextDescType textDescType;

	private String textDesc;

	public TextDescType getTextDescType() {
		return textDescType;
	}

	public void setTextDescType(final TextDescType textDescType) {
		this.textDescType = textDescType;
	}

	public String getTextDesc() {
		return textDesc;
	}

	public void setTextDesc(final String textDesc) {
		this.textDesc = textDesc;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final ProductDescription description = (ProductDescription) o;

		return new EqualsBuilder()
				.append(textDescType, description.textDescType)
				.append(textDesc, description.textDesc)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(textDescType)
				.append(textDesc)
				.toHashCode();
	}

	@Override
	public String toString() {
		return "ProductDescription{"
				+ "textDescType='" + textDescType + '\''
				+ ", textDesc='" + textDesc + '\''
				+ '}';
	}


	@XmlEnum
	public enum TextDescType {
		TILL("TILL_DESCRIPTION"),
		LONG("LONG_DESCRIPTION");

		private String value;

		private static final Map<String, TextDescType> CONSTANTS = new HashMap<String, TextDescType>();

		static {
			for (TextDescType c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		TextDescType(final String value) {
			this.value = value.toUpperCase();
		}

		/**
		 * Map the string values of ProductDescription types to the enum.
		 *
		 * @param value
		 * 		string name of the state
		 * @return State enum matching the description type
		 */
		@JsonCreator
		public static TextDescType fromValue(final String value) {
			final TextDescType constant = CONSTANTS.get(value.toUpperCase());
			if (constant == null) {
				throw new IllegalArgumentException(value);
			} else {
				return constant;
			}
		}

		@Override
		public String toString() {
			return this.value.toUpperCase();
		}

		@JsonValue
		public String value() {
			return this.value.toUpperCase();
		}
	}
}

