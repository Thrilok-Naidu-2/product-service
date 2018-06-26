package com.marksandspencer.extractor.domain.persistence;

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
			final DeliveryType constant = CONSTANTS.get(value);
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
			final FutureDeliveryType constant = CONSTANTS.get(value);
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
