package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.product.enums.BomUnitQuantityEnum;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder( {
		"bomProductId",
		"upc",
		"quantity",
		"unitQuantity"
		})
public class BillOfMaterial {

	@JsonProperty
	private String bomProductId;

	@JsonProperty
	private String upc;

	@JsonProperty
	private Double quantity;

	@JsonProperty
	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	private BomUnitQuantityEnum unitQuantity;

	public String getBomProductId() {
		return bomProductId;
	}

	public String getUpc() {
		return upc;
	}

	public void setUpc(String upc) {
		this.upc = upc;
	}

	public void setBomProductId(final String bomProductId) {
		this.bomProductId = bomProductId;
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
}
