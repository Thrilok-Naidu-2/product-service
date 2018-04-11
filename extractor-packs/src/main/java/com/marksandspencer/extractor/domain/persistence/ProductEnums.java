package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProductEnums {

	public static final String NOT_DEFINED = "NotDefined";

	public enum ProductCategory {
		SINGLE_ART("SingleArticle"),
		SALES_SET("SalesSet"),
		VARIANT_ART("VariantArticle"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, ProductCategory> CONSTANTS = new HashMap<String, ProductCategory>(4);

		static {
			for (ProductCategory c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		ProductCategory(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of ProductType types to the enum.
		 *
		 * @param value
		 * 		string name of the state
		 * @return State enum matching the ProductType type
		 */
		@JsonCreator
		public static ProductCategory fromValue(final String value) {
			final ProductCategory constant = CONSTANTS.get(value);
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

	public enum SeasonCode {
		SP("Spring"),
		SU("Summer"),
		AU("Autumn"),
		WI("Winter"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, SeasonCode> CONSTANTS = new HashMap<String, SeasonCode>(5);

		static {
			for (SeasonCode c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		SeasonCode(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of SeasonCode to the enum.
		 *
		 * @param value
		 * 		string name of the SeasonCode
		 * @return State enum matching the SeasonCode
		 */
		@JsonCreator
		public static SeasonCode fromValue(final String value) {
			final SeasonCode constant = CONSTANTS.get(value);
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

	public enum ProductType {
		FASHION("Fashion"),
		HARD_GOODS("HardGoods"),
		GIFT_CARDS("GiftCards"),
		PERISHABLES("Perishables"),
		FOODS_NON_PERISHABLES("FoodsNonPerishables"),
		HOUSEHOLD_GOODS("HouseholdGoods"),
		PICK_AND_MIX("PickAndMix"),
		RAW_MATERIALS("RawMaterials"),
		MADE_IN_STORE("MadeInStore"),
		FOOD_COUPONS("FoodCoupons"),
		GM_DEPT_BUCKET_CODES("GMDeptBucketCodes"),
		FOOD_NON_STORK("FoodNonStock"),
		LAUNCH_PACK("LaunchPack"),
		GIFT_VOUCHERS("GiftVouchers"),
		TOP_UP_FOR_MOBILE("TopupForMobile"),
		I_TUNES("iTunes"),
		NATIONAL_LOTTERY("NationalLottery"),
		GM_COUPONS("GMCoupons"),
		FOOD_BUCKET_CODES("FoodBucketCodes"),
		GM_SERVICE_ARTICLES("GMServiceArticles"),
		HOSPITALITY_DUMMY_COUPON("HospitalityDummyCoupon"),
		DUMMY_ART_FOR_ART_HIERAR("DummyProductForProductHierarchy"),
		FURNITURE_SUNDRY_ARTICLES("FurnitureSundryProducts"),
		SERVICE("Service"),
		NON_MERCHANDISE_STOCKED("NonMerchandiseStocked"),
		EMPTIES("Empties"),
		CARTON_IDS_PACKAGING("CartonIDsPackaging"),
		PACKAGING_MAT_FOR_EDC_OR_NDC("PackagingMatForEDC"),
		CONSUMABLES("Consumables"),
		REFERENCE_ARTICLE("ReferenceProduct"),
		OTHER("Other"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, ProductType> CONSTANTS = new HashMap<String, ProductType>();

		static {
			for (ProductType c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		ProductType(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of ProductType types to the enum.
		 *
		 * @param value
		 * 		string name of the state
		 * @return State enum matching the ProductType type
		 */
		@JsonCreator
		public static ProductType fromValue(final String value) {
			final ProductType constant = CONSTANTS.get(value);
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

	public enum AssortmentListType {
		C_AND_H("ClothingAndHome"),
		FOODS("Foods"),
		OUTLET("Outlet"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, AssortmentListType> CONSTANTS = new HashMap<String, AssortmentListType>(4);

		static {
			for (AssortmentListType c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		AssortmentListType(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of ProductType types to the enum.
		 *
		 * @param value
		 * 		string name of the state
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

	public enum DemandPlanningStatus {
		ACTIVE("Active"),
		INACTIVE("Inactive"),
		NOT_PLANNED("NotPlanned"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, DemandPlanningStatus> CONSTANTS = new HashMap<String, DemandPlanningStatus>(4);

		static {
			for (DemandPlanningStatus c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		DemandPlanningStatus(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of DemandPlanningStatus types to the enum.
		 *
		 * @param value
		 * 		string name of the state
		 * @return State enum matching the DemandPlanningStatus type
		 */
		@JsonCreator
		public static DemandPlanningStatus fromValue(final String value) {
			final DemandPlanningStatus constant = CONSTANTS.get(value);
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

	public enum CatchweightType {
		CATCHWEIGHT("Catchweight"),
		LOOSE_ITEM("LooseItem"),
		LOOSE_WEIGHED("LooseWeighed"),
		SLICED("Sliced"),
		NOT_DEFINED("NotDefined");

		private String value;

		private static final Map<String, CatchweightType> CONSTANTS = new HashMap<String, CatchweightType>();

		static {
			for (CatchweightType c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		CatchweightType(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of CatchweightType types to the enum.
		 *
		 * @param value
		 * 		string name of the catchweightType
		 * @return enum matching the CatchweightType catchweightType
		 */
		@JsonCreator
		public static CatchweightType fromValue(final String value) {
			final CatchweightType constant = CONSTANTS.get(value);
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
