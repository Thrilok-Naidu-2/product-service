package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.product.enums.BomUnitQuantityEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "bomProductId",
        "upc",
        "quantity",
        "unitQuantity"
        })
public class BillOfMaterial {

    @JsonProperty
    @Schema(description = "Unique identifier of the BOM product. Mapping I0016/ArticleHeader/Article/BOM/BOMComponentArtNo")
    private String bomProductId;

    @JsonProperty
    @Schema(description = "Defines the UPC associated to the BOM article. This is not the UPC of main Article.This is the legacy id used in some legacy applications. "
            + "It should not be used in new/strategic applications unless unavoidable.Mapping I0016/ArticleHeader/Article/BOM/BOMCompIntlArtNo EAN11")
    private String upc;

    @JsonProperty
    @Schema(description = "Indicates the number of raw materials of type BOMProductID in one selling product based on the quantityUnit. Mapped from Article.BOM/ComponentQty")
    private Double quantity;

    @JsonProperty
    @Schema(description = "Units of Measure of the quantity. ISO 3 digits (ISO 20022 Unit Of Measure 2 Code ). EA = Each, P1 = Percent, GR = Gram, ML Millilitre, POR = Portion. Article.BOM/ComponentUOM")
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
