package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Class for the ProductGroups object which is a new view that holds attributes for groups.
 */
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class ProductGroups {

    @JsonProperty
    @Schema(description = "TECHNICAL DEBT. TO BE EDEFINED LATER -The reference to the order group id. map from I0016/Article/OrderType. N=Normal, D=DepositPaid, P=PersonalisedCake, M=MadeToMeasure, 01 = MTOFurniture, 02 = Flowers, 03 = Hospitality, 04 = EnergyProducts, 05 = ChilledHampers")
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private OrderType order;

    @JsonProperty
    @Schema(description = "Represents the ordering group of Articles used in hospitality to manage stock of a product that is used in multiple locations within the store. The HospOrderingGrpID is the ProductID of the Product that is ordered (the parent), "
            + "whereas this product is the child that is sold/stock adjusted. Mapped from I0016/ArticleHeader/HospOrderingGrpID")
    private String hospOrderingGrpID;

    public OrderType getOrder() {
        return order;
    }

    public void setOrder(OrderType order) {
        this.order = order;
    }

    public String getHospOrderingGrpID() {
        return hospOrderingGrpID;
    }

    public void setHospOrderingGrpID(String hospOrderingGrpID) {
        this.hospOrderingGrpID = hospOrderingGrpID;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final ProductGroups productGroups = (ProductGroups) object;

        return new EqualsBuilder()
                .append(order, productGroups.order)
                .append(hospOrderingGrpID, productGroups.hospOrderingGrpID)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(order)
                .append(hospOrderingGrpID)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductGroups{"
                + "order='" + order + '\''
                + "HospOrderingGrpID='" + hospOrderingGrpID + '\''
                + '}';
    }

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public enum OrderType implements EnumCustomConvertable {

        NORMAL("Normal"),
        DEPOSIT_PAID("DepositPaid"),
        PERSONALISED_CAKE("PersonalizedCake"),
        MADE_TO_MEASURE("MadeToMeasure"),
        MTO_FURNITURE("MTOFurniture"),
        FLOWERS("Flowers"),
        HOSPITALITY("Hospitality"),
        ENERGY_PRODUCTS("EnergyProducts"),
        CHILLED_HAMPERS("ChilledHampers"),
        NOT_DEFINED("NotDefined");

        private String value;

        OrderType(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of OrderType types to the enum.
         *
         * @param value
         *         string name of the state
         * @return State enum matching the OrderType type
         */
        @JsonCreator
        public static OrderType fromValue(final String value) {
            return EnumMapping.getEnum(OrderType.class, value);
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }
    }
}