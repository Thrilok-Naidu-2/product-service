package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;

import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class DeliveryMethodEnums {

    public static final String NOT_DEFINED = "NotDefined";

    public enum DeliveryType implements EnumCustomConvertable {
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

        static {
            EnumMapping.CONSTANTS.put(DeliveryType.class,
                    stream(values()).collect(toMap(DeliveryType::value, Function.identity())));
        }

        DeliveryType(final String value) {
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
        public static DeliveryType fromValue(final String value) {
            return EnumMapping.getEnum(DeliveryType.class, value);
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



    public enum FutureDeliveryType implements EnumCustomConvertable {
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

        static {
            EnumMapping.CONSTANTS.put(FutureDeliveryType.class,
                    stream(values()).collect(toMap(FutureDeliveryType::value, Function.identity())));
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
        public static FutureDeliveryType fromValue(final String value) {
            return EnumMapping.getEnum(FutureDeliveryType.class, value);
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
