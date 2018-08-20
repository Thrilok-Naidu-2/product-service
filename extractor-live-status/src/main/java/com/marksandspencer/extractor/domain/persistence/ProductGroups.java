package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * Class for the ProductGroups object which is a new view that holds attributes for groups.
 */
@JsonInclude(value = JsonInclude.Include.NON_DEFAULT, content = JsonInclude.Include.NON_DEFAULT)
public class ProductGroups {

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_DEFAULT, content = JsonInclude.Include.NON_DEFAULT)
    private OrderType order;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_DEFAULT, content = JsonInclude.Include.NON_DEFAULT)
    private String hospOrderingGrpID;

    public ProductGroups() {
    }

    public OrderType getOrder() {
        return order;
    }

    public void setOrder(OrderType order) {
        this.order = order;
    }

    public String getHospOrderingGrpID() {
        return hospOrderingGrpID;
    }

    public void setHospOrderingGrpID(final String hospOrderingGrpID) {
        this.hospOrderingGrpID = hospOrderingGrpID;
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
                + ", hospOrderingGrpID='" + hospOrderingGrpID + '\''
                + '}';
    }

    @JsonInclude(content = JsonInclude.Include.NON_DEFAULT, value = JsonInclude.Include.NON_DEFAULT)
    public enum OrderType {
        NORMAL("Normal"),
        DEPOSIT_PAID("DepositPaid"),
        PERSONALISED_CAKE("PersonalizedCake"),
        MADE_TO_MEASURE("MadeToMeasure"),
        MTO_FURNITURE("MTOFurniture"),
        FLOWERS("Flowers"),
        HOSPITALITY("Hospitality"),
        ENERGY_PRODUCTS("EnergyProducts"),
        CHILLED_HAMPERS("ChilledHampers"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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
