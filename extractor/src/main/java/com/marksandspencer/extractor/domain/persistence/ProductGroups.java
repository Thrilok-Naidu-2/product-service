package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlEnum;
import java.util.HashMap;
import java.util.Map;

/**
 * Class for the ProductGroups object which is a new view that holds attributes for groups.
 */
public class ProductGroups {

    @JsonProperty
    @XStreamAlias("OrderType")
    private OrderType order;

    public OrderType getOrder() {
        return order;
    }

    public void setOrder(OrderType order) {
        this.order = order;
    }

    @Override

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductGroups productGroups = (ProductGroups) o;

        return new EqualsBuilder()
                .append(order, productGroups.order)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(order)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductGroups{"
                + "order='" + order + '\''
                + '}';
    }

    @XmlEnum
    public enum OrderType {
        NORMAL("Normal"),
        DEPOSIT_PAID("DepositPaid"),
        PERSONALISED("PersonalizedCake"),
        MADE_TO_MEASURE("MadeToMeasure"),
        MTO_FURNITURE("MTOFurniture"),
        FLOWERS("Flowers"),
        HOSPITALITY("Hospitality"),
        ENERGY_PRODUCTS("EnergyProducts"),
        CHILLED_HAMPERS("ChilledHampers");

        private String value;

        private static final Map<String, OrderType> CONSTANTS = new HashMap<String, OrderType>();

        static {
            for (OrderType c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        OrderType(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of OrderType types to the enum.
         *
         * @param value
         * 		string name of the state
         * @return State enum matching the OrderType type
         */
        @JsonCreator
        public static OrderType fromValue(final String value) {
            final OrderType constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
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
