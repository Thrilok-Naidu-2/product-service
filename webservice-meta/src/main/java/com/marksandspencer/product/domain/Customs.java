package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class Customs {

	@JsonProperty
	private String commodityCode;

	public String getCommodityCode() {
		return commodityCode;
	}

	public void setCommodityCode(final String commodityCode) {
		this.commodityCode = commodityCode;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final Customs product = (Customs) o;

		return new EqualsBuilder()
				.append(commodityCode, product.commodityCode)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(commodityCode)
				.toHashCode();
	}

	@Override
	public String toString() {
		return "Customs{"
				+ "commodityCode='" + commodityCode + '\''
				+ '}';
	}
}

