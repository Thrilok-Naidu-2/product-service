package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProductEnums {

    public static final String NOT_DEFINED = "NotDefined";

    public enum AssortmentListType {
        C_AND_H("ClothingAndHome"),
        FOODS("Foods"),
        OUTLET("Outlet"),
        NOT_DEFINED(ProductEnums.NOT_DEFINED);

        private String value;

        private static final Map<String, AssortmentListType> CONSTANTS = new HashMap<String, AssortmentListType>(4);

        static {
            for (AssortmentListType assortmentListType : values()) {
                CONSTANTS.put(assortmentListType.value, assortmentListType);
            }
        }

        AssortmentListType(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of ProductType types to the enum.
         *
         * @param value
         *         string name of the state
         * @return State enum matching the ProductType type
         */
        @JsonCreator
        public static AssortmentListType fromValue(final String value) {
            final AssortmentListType constant = CONSTANTS.get(value);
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
