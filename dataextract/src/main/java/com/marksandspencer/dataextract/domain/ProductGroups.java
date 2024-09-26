package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

/**
 * Class for the ProductGroups object which is a new view that holds attributes for groups.
 */
public class ProductGroups {

    @JsonProperty
    private OrderType order;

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
                + "hospOrderingGrpID='" + order + '\''
                + '}';
    }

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


        static {
            EnumMapping. CONSTANTS.put(ProductGroups.OrderType.class,
                    stream(ProductGroups.OrderType.values()).collect(toMap(ProductGroups.OrderType::value, Function.identity())));
        }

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
            return EnumMapping.getEnum(ProductGroups.OrderType.class, value);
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