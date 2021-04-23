package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.enums.ProductEnums;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Description {

	@JsonProperty("textDescType")
	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	private ProductEnums.TextDescType type;

	@JsonProperty("textDesc")
	private String description;

	@JsonProperty("textLanguage")
	private String language;


	public ProductEnums.TextDescType getType() {
		return type;
	}

	public void setType(ProductEnums.TextDescType type) {
		this.type = type;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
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

		if (getType() != that.getType()) {
			return false;
		}
		if (!getDescription().equals(that.getDescription())) {
			return false;
		}
		return getLanguage().equals(that.getLanguage());
	}

	@Override
	public int hashCode() {
		int result = getType().hashCode();
		result = 31 * result + getDescription().hashCode();
		result = 31 * result + getLanguage().hashCode();
		return result;
	}

	@Override
	public String toString() {
		return "Description{"
				+ "type="
				+ type
				+ ", description='" + description + '\''
				+ ", language='" + language + '\''
				+ '}';
	}

}
