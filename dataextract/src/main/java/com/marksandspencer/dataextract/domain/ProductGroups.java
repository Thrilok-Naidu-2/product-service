package com.marksandspencer.dataextract.domain;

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
    private OrderType orderType;

    public OrderType getOrderType() {
        return orderType;
    }

    public void setOrderType(ProductGroups.OrderType orderType) {
        this.orderType = orderType;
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
                .append(orderType, productGroups.orderType)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(orderType)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductGroups{"
                + "orderType='" + orderType + '\''
                + '}';
    }


    @XmlEnum
    public enum OrderType {
        NORMAL("Normal"),
        DEPOSIT_PAID("Deposit Paid"),
        PERSONALISED("Personalised"),
        MADE_TO_MEASURE("Made to measure"),
        MTO_FURNITURE("MTO Furniture"),
        FLOWERS("Flowers"),
        HOSPITALITY("Hospitality"),
        ENERGY_PRODUCTS("Energy Products"),
        CHILLED_HAMPERS("Chilled Hampers");

        private String value;

        private static final Map<String, ProductGroups.OrderType> CONSTANTS = new HashMap<String, ProductGroups.OrderType>();

        static {
            for (ProductGroups.OrderType c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        OrderType(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of ProductType types to the enum.
         *
         * @param value
         * 		string name of the state
         * @return State enum matching the ProductType type
         */
        @JsonCreator
        public static ProductGroups.OrderType fromValue(final String value) {
            final ProductGroups.OrderType constant = CONSTANTS.get(value);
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