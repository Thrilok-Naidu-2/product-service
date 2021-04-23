package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.enums.ProductEnums;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Description {

	@JsonProperty("textDescType")
	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	private ProductEnums.TextDescType textDescType;

	@JsonProperty("textDesc")
	private String textDesc;

	@JsonProperty("textLanguage")
	private String textLanguage;


	public ProductEnums.TextDescType getTextDescType() {
		return textDescType;
	}

	public void setTextDescType(ProductEnums.TextDescType textDescType) {
		this.textDescType = textDescType;
	}

	public String getTextDesc() {
		return textDesc;
	}

	public void setTextDesc(String textDesc) {
		this.textDesc = textDesc;
	}

	public String getTextLanguage() {
		return textLanguage;
	}

	public void setTextLanguage(String textLanguage) {
		this.textLanguage = textLanguage;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Description)) {
			return false;
		}

		final Description that = (Description) o;

		if (getTextDescType() != that.getTextDescType()) {
			return false;
		}
		if (!getTextDesc().equals(that.getTextDesc())) {
			return false;
		}
		return getTextLanguage().equals(that.getTextLanguage());
	}

	@Override
	public int hashCode() {
		int result = getTextDescType().hashCode();
		result = 31 * result + getTextDesc().hashCode();
		result = 31 * result + getTextLanguage().hashCode();
		return result;
	}

	@Override
	public String toString() {
		return "Description{"
				+ "textDescType="
				+ textDescType
				+ ", textDesc='" + textDesc + '\''
				+ ", textLanguage='" + textLanguage + '\''
				+ '}';
	}

}
