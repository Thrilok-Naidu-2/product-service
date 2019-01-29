package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;

import java.util.HashMap;
import java.util.Map;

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

		private static final Map<String, DeliveryType> CONSTANTS = new HashMap<String, DeliveryType>(3);

		static {
			for (DeliveryType c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		DeliveryType(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of TextDescType types to the enum.
		 *
		 * @param value
		 * 		string name of the state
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

		private static final Map<String, FutureDeliveryType> CONSTANTS = new HashMap<String, FutureDeliveryType>(3);

		static {
			for (FutureDeliveryType c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		FutureDeliveryType(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of TextDescType types to the enum.
		 *
		 * @param value
		 * 		string name of the state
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
