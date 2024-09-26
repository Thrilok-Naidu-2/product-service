package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

/**
 * Class for the StoreDisplaySales object which is a new view that holds attributes for store display or means of sale.
 */
public class StoreDisplaySales {

    @JsonProperty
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

    public void setHospStkMovementType(HospStkMoveType hospStkMovementType) {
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
                .append(hospStkMovementType, storeDisplaySales.hospStkMovementType)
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

    public enum DisplayMethod implements EnumCustomConvertable {
        UNIT("Unit"),
        DISPLAY_PACK("DisplayPack"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

        private String value;

        private static final Map<String, DisplayMethod> CONSTANTS = new HashMap<String, DisplayMethod>();

        static {
            EnumMapping.CONSTANTS.put(StoreDisplaySales.DisplayMethod.class,
                    stream(StoreDisplaySales.DisplayMethod.values()).collect(toMap(StoreDisplaySales.DisplayMethod::value, Function.identity())));
        }

        DisplayMethod(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of DisplayMethod types to the enum.
         *
         * @param value
         *         string name of the displayMethod
         * @return enum matching the DisplayMethod displayMethod
         */
        @JsonCreator
        public static DisplayMethod fromValue(final String value) {
            return EnumMapping.getEnum(StoreDisplaySales.DisplayMethod.class, value);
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

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public enum HospStkMoveType implements EnumCustomConvertable {
        AUTOMATIC("Automatic"),
        MANUAL("Manual"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

        private String value;

        static {
            EnumMapping.CONSTANTS.put(StoreDisplaySales.HospStkMoveType.class,
                    stream(StoreDisplaySales.HospStkMoveType.values()).collect(toMap(StoreDisplaySales.HospStkMoveType::value, Function.identity())));
        }

        HospStkMoveType(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of DisplayMethod types to the enum.
         *
         * @param value
         *         string name of the displayMethod
         * @return enum matching the DisplayMethod displayMethod
         */
        @JsonCreator
        public static HospStkMoveType fromValue(final String value) {
            return EnumMapping.getEnum(StoreDisplaySales.HospStkMoveType.class, value);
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
