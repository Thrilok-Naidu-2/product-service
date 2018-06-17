package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class DeliveryData {
	@JsonProperty
	private String deliveryMethod;

	@JsonProperty
	private String delMethDesc;

	@JsonProperty
	private String futureDeliveryMethod;

	@JsonProperty
	private String futDelMethDesc;

	@JsonProperty
	private String futDelMethDate;

	public String getDeliveryMethod() {
		return deliveryMethod;
	}

	public void setDeliveryMethod(String deliveryMethod) {
		this.deliveryMethod = deliveryMethod;
	}

	public String getDelMethDesc() {
		return delMethDesc;
	}

	public void setDelMethDesc(String delMethDesc) {
		this.delMethDesc = delMethDesc;
	}

	public String getFutureDeliveryMethod() {
		return futureDeliveryMethod;
	}

	public void setFutureDeliveryMethod(String futureDeliveryMethod) {
		this.futureDeliveryMethod = futureDeliveryMethod;
	}

	public String getFutDelMethDesc() {
		return futDelMethDesc;
	}

	public void setFutDelMethDesc(String futDelMethDesc) {
		this.futDelMethDesc = futDelMethDesc;
	}

	public String getFutDelMethDate() {
		return futDelMethDate;
	}

	public void setFutDelMethDate(String futDelMethDate) {
		this.futDelMethDate = futDelMethDate;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final DeliveryData deliverydata = (DeliveryData) o;

		return new EqualsBuilder()
				.append(deliveryMethod, deliverydata.deliveryMethod)
				.append(delMethDesc, deliverydata.delMethDesc)
				.append(futureDeliveryMethod, deliverydata.futureDeliveryMethod)
				.append(futDelMethDesc, deliverydata.futDelMethDesc)
				.append(futDelMethDate, deliverydata.futDelMethDate)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(deliveryMethod)
				.append(delMethDesc)
				.append(futureDeliveryMethod)
				.append(futDelMethDesc)
				.append(futDelMethDate)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("deliveryMethod", deliveryMethod)
				.append("delMethDesc", delMethDesc)
				.append("futureDeliveryMethod", futureDeliveryMethod)
				.append("futDelMethDesc", futDelMethDesc)
				.append("futDelMethDate", futDelMethDate)
				.toString();
	}
}
