package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.enums.BomUnitQuantityEnum;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BillOfMaterial implements Comparable<BillOfMaterial> {

	@JsonProperty
	private String bomProductId;

	@JsonProperty
	private String upc;

	@JsonProperty
	private Double quantity;

	@JsonProperty
	private BomUnitQuantityEnum unitQuantity;

	public String getBomProductId() {
		return bomProductId;
	}

	public void setBomProductId(final String bomProductId) {
		this.bomProductId = bomProductId;
	}

	public String getUpc() {
		return upc;
	}

	public void setUpc(String upc) {
		this.upc = upc;
	}

	public Double getQuantity() {
		return quantity;
	}

	public void setQuantity(final Double quantity) {
		this.quantity = quantity;
	}

	public BomUnitQuantityEnum getUnitQuantity() {
		return unitQuantity;
	}

	public void setUnitQuantity(final BomUnitQuantityEnum unitQuantity) {
		this.unitQuantity = unitQuantity;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final BillOfMaterial bom = (BillOfMaterial) o;

		return new EqualsBuilder()
				.append(bomProductId, bom.bomProductId)
				.append(upc, bom.upc)
				.append(quantity, bom.quantity)
				.append(unitQuantity, bom.unitQuantity)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(bomProductId)
				.append(upc)
				.append(quantity)
				.append(unitQuantity)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("bomProductId", bomProductId)
				.append("upc", upc)
				.append("quantity", quantity)
				.append("unitQuantity", unitQuantity)
				.toString();
	}

	@Override
	public int compareTo(BillOfMaterial o) {
		return this.getBomProductId().compareTo(o.getBomProductId());
	}
}
