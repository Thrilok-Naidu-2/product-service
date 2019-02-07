package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

/**
 * Class for the StoreDisplaySales object which is a new view that holds attributes for store display or means of sale.
 */
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class StoreDisplaySales {

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private DisplayMethod displayMethod;

    @JsonProperty
    private Boolean couponAccepted;

    @JsonProperty
    private Boolean serviceWarranty;

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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

    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    public enum DisplayMethod implements EnumCustomConvertable {

        UNIT("Unit"),
        DISPLAY_PACK("DisplayPack"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

        private String value;

        DisplayMethod(final String value) {
            this.value = value;
        }

        static {
            EnumMapping.CONSTANTS.put(DisplayMethod.class,
                    stream(DisplayMethod.values()).collect(toMap(DisplayMethod::value, Function.identity())));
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
            return EnumMapping.getEnum(DisplayMethod.class, value);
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
    public enum HospStkMoveType implements EnumCustomConvertable {

        AUTOMATIC("Automatic"),
        MANUAL("Manual"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

        private String value;


        HospStkMoveType(final String value) {
            this.value = value;
        }

        static {
            EnumMapping.CONSTANTS.put(HospStkMoveType.class,
                    stream(HospStkMoveType.values()).collect(toMap(HospStkMoveType::value, Function.identity())));
        }


        /**
         * Map the string values of DisplayMethod types to the enum.
         *
         * @param value
         * 		string name of the displayMethod
         * @return enum matching the DisplayMethod displayMethod
         */
        @JsonCreator
        public static HospStkMoveType fromValue(final String value) {
            return EnumMapping.getEnum(HospStkMoveType.class, value);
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
