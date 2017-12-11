package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Class for the ProductCustomTax object which is a new view that holds attributes for CustomTax.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductCustomTax {

	@JsonProperty
	@XStreamAlias("CommodityCode")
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

		final ProductCustomTax product = (ProductCustomTax) o;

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
		return "ProductCustomTax{"
				+ "commodityCode='" + commodityCode + '\''
				+ '}';
	}

}
