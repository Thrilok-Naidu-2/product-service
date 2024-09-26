package com.marksandspencer.eventgenerator.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;


@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class DeliveryMethodEnums {

    public static final String NOT_DEFINED = "NotDefined";

    public enum DeliveryType {
        AMBIENT("Ambient"),
        REPLENISHMENT2("Replenishment2"),
        COLDCHAIN("ColdChain"),
        DIRECTVIADEPOT2("DirectViaDepot2"),
        FROZEN("Frozen"),
        HORTAMBIENT("HortAmbient"),
        DIRECTVIADEPOT("DirectViaDepot"),
        LONGLIFEAMBIENT("LongLifeAmbient"),
        REPLENISHMENT("Replenishment"),
        PICKANDPACK("PickAndPack"),
        ENGLISHMILK("EnglishMilk"),
        LONGLIFEAMBIENT2("LongLifeAmbient2"),
        AMBIENTORDERING("AmbientOrdering"),
        COLDCHAINORDERING("ColdChainOrdering"),
        NOT_DEFINED(DeliveryMethodEnums.NOT_DEFINED);

        private String value;

        DeliveryType(final String value) {
            this.value = value;
        }

        private static final Map<String, DeliveryType> CONSTANTS = new HashMap<>();

        static {
            for (DeliveryType deliveryType : values()) {
                CONSTANTS.put(deliveryType.value, deliveryType);
            }
        }

        /**
         * Map the string values of TextDescType types to the enum.
         *
         * @param value
         *         string name of the state
         * @return State enum matching the TextDescType type
         */
        @JsonCreator
        public static DeliveryType fromValue(String value) {
            DeliveryType constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

        @JsonValue
        public String value() {
            return value;
        }

        @Override
        public String toString() {
            return value;
        }
    }


    public enum FutureDeliveryType {
        AMBIENT("Ambient"),
        REPLENISHMENT2("Replenishment2"),
        COLDCHAIN("ColdChain"),
        DIRECTVIADEPOT2("DirectViaDepot2"),
        FROZEN("Frozen"),
        HORTAMBIENT("HortAmbient"),
        DIRECTVIADEPOT("DirectViaDepot"),
        LONGLIFEAMBIENT("LongLifeAmbient"),
        REPLENISHMENT("Replenishment"),
        PICKANDPACK("PickAndPack"),
        ENGLISHMILK("EnglishMilk"),
        LONGLIFEAMBIENT2("LongLifeAmbient2"),
        AMBIENTORDERING("AmbientOrdering"),
        COLDCHAINORDERING("ColdChainOrdering"),
        NOT_DEFINED(DeliveryMethodEnums.NOT_DEFINED);

        private String value;

        private static final Map<String, FutureDeliveryType> CONSTANTS = new HashMap<String, FutureDeliveryType>();

        static {
            for (FutureDeliveryType futureDeliveryType : values()) {
                CONSTANTS.put(futureDeliveryType.value, futureDeliveryType);
            }
        }

        FutureDeliveryType(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of TextDescType types to the enum.
         *
         * @param value
         *         string name of the state
         * @return State enum matching the TextDescType type
         */
        @JsonCreator
        public static FutureDeliveryType fromValue(String value) {
            FutureDeliveryType constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

        @JsonValue
        public String value() {
            return value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

}
