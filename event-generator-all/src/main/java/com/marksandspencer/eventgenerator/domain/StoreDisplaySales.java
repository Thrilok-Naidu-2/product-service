package com.marksandspencer.eventgenerator.domain;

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
 * Class for the StoreDisplaySales object which is a new view that holds attributes for store display or means of sale.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class StoreDisplaySales {

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private DisplayMethod displayMethod;

    @JsonProperty
    private Boolean couponAccepted;

    @JsonProperty
    private Boolean serviceWarranty;

    @JsonProperty
    private HospStkMoveType hospStkMovementType;

    public DisplayMethod getDisplayMethod() {
        return displayMethod;
    }

    public void setDisplayMethod(DisplayMethod displayMethod) {
        this.displayMethod = displayMethod;
    }

    public Boolean isCouponAccepted() {
        return couponAccepted;
    }

    public void setCouponAccepted(Boolean couponAccepted) {
        this.couponAccepted = couponAccepted;
    }

    public Boolean isServiceWarranty() {
        return serviceWarranty;
    }

    public void setServiceWarranty(Boolean serviceWarranty) {
        this.serviceWarranty = serviceWarranty;
    }

    public HospStkMoveType getHospStkMovementType() {
        return hospStkMovementType;
    }

    public void setHospStkMovementType(final HospStkMoveType hospStkMovementType) {
        this.hospStkMovementType = hospStkMovementType;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        final StoreDisplaySales storeDisplaySales = (StoreDisplaySales) object;

        return new EqualsBuilder()
                .append(displayMethod, storeDisplaySales.displayMethod)
                .append(couponAccepted, storeDisplaySales.couponAccepted)
                .append(serviceWarranty, storeDisplaySales.serviceWarranty)
                .append(hospStkMovementType, hospStkMovementType)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(displayMethod)
                .append(couponAccepted)
                .append(serviceWarranty)
                .append(hospStkMovementType)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "StoreDisplaySales{"
                + "displayMethod='" + displayMethod + '\''
                + "couponAccepted='" + couponAccepted + '\''
                + "serviceWarranty='" + serviceWarranty + '\''
                + "hospStkMovementType='" + hospStkMovementType + '\''
                + '}';
    }

    public enum DisplayMethod {
        UNIT("Unit"),
        DISPLAY_PACK("DisplayPack"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

        private final String value;

        DisplayMethod(final String value) {
            this.value = value;
        }

        private static final Map<String, DisplayMethod> CONSTANTS = new HashMap<>();

        static {
            for (DisplayMethod displayMethod : values()) {
                CONSTANTS.put(displayMethod.value, displayMethod);
            }
        }

        /**
         * Map the string values of DisplayMethod types to the enum.
         *
         * @param value
         *         string name of the displayMethod
         * @return enum matching the DisplayMethod displayMethod
         */
        @JsonCreator
        public static DisplayMethod fromValue(String value) {
            DisplayMethod constant = CONSTANTS.get(value);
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

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public enum HospStkMoveType {
        AUTOMATIC("Automatic"),
        MANUAL("Manual");

        private final String value;

        HospStkMoveType(final String value) {
            this.value = value;
        }

        private static final Map<String, HospStkMoveType> CONSTANTS = new HashMap<>();

        static {
            for (HospStkMoveType hospStkMoveType : values()) {
                CONSTANTS.put(hospStkMoveType.value, hospStkMoveType);
            }
        }

        /**
         * Map the string values of DisplayMethod types to the enum.
         *
         * @param value
         *         string name of the displayMethod
         * @return enum matching the DisplayMethod displayMethod
         */
        @JsonCreator
        public static HospStkMoveType fromValue(String value) {
            HospStkMoveType constant = CONSTANTS.get(value);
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
