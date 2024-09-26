package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.dataextract.enums.BomUnitQuantityEnum;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BillOfMaterial {

    @JsonProperty
    private String bomProductId;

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
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final BillOfMaterial bom = (BillOfMaterial) object;

        return new EqualsBuilder()
                .append(bomProductId, bom.bomProductId)
                .append(quantity, bom.quantity)
                .append(unitQuantity, bom.unitQuantity)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(bomProductId)
                .append(quantity)
                .append(unitQuantity)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("bomProductId", bomProductId)
                .append("quantity", quantity)
                .append("unitQuantity", unitQuantity)
                .toString();
    }
}
