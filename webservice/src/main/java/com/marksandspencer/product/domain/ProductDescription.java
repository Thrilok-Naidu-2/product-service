package com.marksandspencer.product.domain;


import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlType(propOrder = {
		"textDescType",
		"textDesc",
		"textLanguage"
		})
@XmlRootElement(name = "productDescription")
public class ProductDescription {

	private TextDescType textDescType;

	private String textDesc;

	private String textLanguage;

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
				.append(textLanguage, description.textLanguage)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(textDescType)
				.append(textDesc)
				.append(textLanguage)
				.toHashCode();
	}

	@Override
	public String toString() {
		return "ProductDescription{"
				+ "textDescType='" + textDescType + '\''
				+ ", textDesc='" + textDesc + '\''
				+ ", textLanguage='" + textLanguage + '\''
				+ '}';
	}

	public String getTextLanguage() {
		return textLanguage;
	}

	public void setTextLanguage(final String textLanguage) {
		this.textLanguage = textLanguage;
	}

	@XmlEnum
	public enum TextDescType {
		TILL,
		LONG;

	}
}

