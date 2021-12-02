package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.Parameter;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class FreshChilled {

	@JsonProperty
	@Parameter(description = "True- identifies the product should appear on the till card sited at each till in stores. A product should appear on the tillcard if it is not barcoded (it should have a short code instead). I0016/ArticleHeader/Article/TillCardInd. True if a value (i.e. 1, 2 or 3)")
	private Boolean tillcard;

	@JsonProperty
	@Parameter(description = "Indicator to show whether product is loose or pre-packed. True implies loose.Mapped from I0016/ArticleHeader/Article/POS/ScalesGroup where POS/SalesOrg = 1000 & POS/DistrributionChannel= 01. True if a value (i.e. 1 or 2)")
	private Boolean typeCode;

	@JsonProperty
	@Parameter(description = "Defines the type of catchweight. Mapped from I0016/ArticleHeader/Article/POS/UnitType, where POS/SalesOrg = 1000 & POS/DistrributionChannel= 01. CW = Catchweight, LI = LooseItem, LW = LooseWeighed, SL = Sliced. "
			+ "CW implies that the product is bought in eachs and sold in KG - hence cost price is in each and selling price in KGs. This leads to a necessity that to calculate margin an average price in eaches is required")
	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	private ProductEnums.CatchweightType catchweightType;

	public Boolean isTillcard() {
		return tillcard;
	}

	public void setTillcard(final Boolean tillcard) {
		this.tillcard = tillcard;
	}

	public Boolean isTypeCode() {
		return typeCode;
	}

	public void setTypeCode(final Boolean typeCode) {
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