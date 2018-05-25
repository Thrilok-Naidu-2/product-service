package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class FreshChilled {

	@JsonProperty
	private boolean tillcard;

	@JsonProperty
	private boolean typeCode;

	@JsonProperty
	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	private ProductEnums.CatchweightType catchweightType;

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

	public ProductEnums.CatchweightType getCatchweightType() {
		return catchweightType;
	}

	public void setCatchweightType(final ProductEnums.CatchweightType catchweightType) {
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
}