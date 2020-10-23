package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class Tariffs {

	@JsonProperty
	private String function;

	@JsonProperty
	private String countryCode;

	@JsonProperty
	private ProductEnums.RecordTypeDescription recordTypeDescription;

	@JsonProperty
	private List<Tariff> tariff;

	public String getFunction() {
		return function;
	}

	public void setFunction(final String function) {
		this.function = function;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(final String countryCode) {
		this.countryCode = countryCode;
	}

	public ProductEnums.RecordTypeDescription getRecordTypeDescription() {
		return recordTypeDescription;
	}

	public void setRecordTypeDescription(final ProductEnums.RecordTypeDescription recordTypeDescription) {
		this.recordTypeDescription = recordTypeDescription;
	}

	public List<Tariff> getTariff() {
		return tariff;
	}

	public void setTariff(final List<Tariff> tariff) {
		this.tariff = tariff;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (!(o instanceof Tariffs)) {
			return false;
		}

		final Tariffs tariffs = (Tariffs) o;

		return new EqualsBuilder()
				.append(getFunction(), tariffs.getFunction())
				.append(getCountryCode(), tariffs.getCountryCode())
				.append(getRecordTypeDescription(), tariffs.getRecordTypeDescription())
				.append(getTariff(), tariffs.getTariff())
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(getFunction())
				.append(getCountryCode())
				.append(getRecordTypeDescription())
				.append(getTariff())
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("function", function)
				.append("countryCode", countryCode)
				.append("recordTypeDescription", recordTypeDescription)
				.append("tariff", tariff)
				.toString();
	}
}