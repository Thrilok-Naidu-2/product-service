package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * Class for the StoreDisplaySales object which is a new view that holds attributes for store display or means of sale.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class StoreDisplaySales {

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private DisplayMethod displayMethod;

    @JsonProperty
    private boolean couponAccepted;

    @JsonProperty
    private boolean serviceWarranty;

    public DisplayMethod getDisplayMethod() {
        return displayMethod;
    }

    public void setDisplayMethod(DisplayMethod displayMethod) {
        this.displayMethod = displayMethod;
    }

    public boolean isCouponAccepted() {
        return couponAccepted;
    }

    public void setCouponAccepted(boolean couponAccepted) {
        this.couponAccepted = couponAccepted;
    }

    public boolean isServiceWarranty() {
        return serviceWarranty;
    }

    public void setServiceWarranty(boolean serviceWarranty) {
        this.serviceWarranty = serviceWarranty;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final StoreDisplaySales storeDisplaySales = (StoreDisplaySales) o;

        return new EqualsBuilder()
                .append(displayMethod, storeDisplaySales.displayMethod)
                .append(couponAccepted, storeDisplaySales.couponAccepted)
                .append(serviceWarranty, storeDisplaySales.serviceWarranty)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(displayMethod)
                .append(couponAccepted)
                .append(serviceWarranty)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "StoreDisplaySales{"
                + "displayMethod='" + displayMethod + '\''
                + "couponAccepted='" + couponAccepted + '\''
                + "serviceWarranty='" + serviceWarranty + '\''
                + '}';
    }

    public enum DisplayMethod {
        UNIT("Unit"),
        DISPLAY_PACK("DisplayPack"),
        NOT_DEFINED("NotDefined");

        private String value;

        private static final Map<String, DisplayMethod> CONSTANTS = new HashMap<String, DisplayMethod>();

        static {
            for (DisplayMethod c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        DisplayMethod(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of DisplayMethod types to the enum.
         *
         * @param value
         * 		string name of the displayMethod
         * @return enum matching the DisplayMethod displayMethod
         */
        @JsonCreator
        public static DisplayMethod fromValue(final String value) {
            final DisplayMethod constant = CONSTANTS.get(value);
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
