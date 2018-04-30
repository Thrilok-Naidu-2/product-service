package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProductEnums {

	public static final String NOT_DEFINED = "NotDefined";

	public enum TextDescType {
		TILL("TILL"),
		LONG("LONG"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, TextDescType> CONSTANTS = new HashMap<String, TextDescType>(3);

		static {
			for (TextDescType c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		TextDescType(final String value) {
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
		public static TextDescType fromValue(final String value) {
			final TextDescType constant = CONSTANTS.get(value);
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

	public enum BaseTradeItemFormat {
		EA("EA"), KGM("KGM"), UNKNOWN(""), NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, BaseTradeItemFormat> CONSTANTS = new HashMap<String, BaseTradeItemFormat>(4);

		static {
			for (BaseTradeItemFormat c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		BaseTradeItemFormat(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of BaseTradeItemFormat types to the enum.
		 *
		 * @param value
		 * 		string name of the state
		 * @return State enum matching the BaseTradeItemFormat type
		 */
		@JsonCreator
		public static BaseTradeItemFormat fromValue(final String value) {
			final BaseTradeItemFormat constant = CONSTANTS.get(value);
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

	public enum PeriodIndicatorEnum {
		H("Hour"),
		D("Day"),
		W("Week"),
		M("Month"),
		Y("Year"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, PeriodIndicatorEnum> CONSTANTS = new HashMap<String, PeriodIndicatorEnum>(4);

		static {
			for (PeriodIndicatorEnum c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		PeriodIndicatorEnum(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of PeriodIndicatorEnum types to the enum.
		 *
		 * @param value
		 * 		string name of the state
		 * @return State enum matching the PeriodIndicatorEnum type
		 */
		@JsonCreator
		public static PeriodIndicatorEnum fromValue(final String value) {
			final PeriodIndicatorEnum constant = CONSTANTS.get(value);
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

	public enum BarcodeType {
		UPC("UPC"),
		EAN13("EAN13"),
		EAN8("EAN8"),
		SHORTCODE("SHORTCODE"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, BarcodeType> CONSTANTS = new HashMap<String, BarcodeType>(5);

		static {
			for (BarcodeType c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		BarcodeType(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of Barcode type to the enum.
		 *
		 * @param value
		 * 		string name of the barcode type
		 * @return State enum matching the barcode type
		 */
		@JsonCreator
		public static BarcodeType fromValue(final String value) {
			final BarcodeType constant = CONSTANTS.get(value);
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

	public enum ColourChart {
		MANDS("MandS"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, ColourChart> CONSTANTS = new HashMap<String, ColourChart>(2);

		static {
			for (ColourChart c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		ColourChart(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of ColourChart types to the enum.
		 *
		 * @param value
		 * 		string name of the state
		 * @return State enum matching the ColourChart type
		 */
		@JsonCreator
		public static ColourChart fromValue(final String value) {
			final ColourChart constant = CONSTANTS.get(value);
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

	public enum BoxedHanging {
		BOXED("Boxed"),
		HANGING("Hanging"),
		FREIGHT_BOX_STANDARD_HANGING("FreightBoxStandardHanging"),
		STANDARD_BOX_DISPLAY_HANGING("StandardBoxDisplayHanging"),
		FOODS("Foods"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, BoxedHanging> CONSTANTS = new HashMap<String, BoxedHanging>();

		static {
			for (BoxedHanging c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		BoxedHanging(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of BoxedHanging types to the enum.
		 *
		 * @param value
		 * 		string name of the state
		 * @return State enum matching the BoxedHanging type
		 */
		@JsonCreator
		public static BoxedHanging fromValue(final String value) {
			final BoxedHanging constant = CONSTANTS.get(value);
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

	public enum BomUnitQuantity {

		P1("Percent"),
		EA("Each"),
		GR("Gram"),
		ML("Millilitre"),
		POR("Portion"),
		ND(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, BomUnitQuantity> CONSTANTS = new HashMap<>();

		static {
			for (BomUnitQuantity c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		BomUnitQuantity(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of BomUnitQuantity types to the enum.
		 *
		 * @param value
		 * 		string name of the UnitQuantity
		 * @return UnitQuantity enum matching the BomUnitQuantity type
		 */
		@JsonCreator
		public static BomUnitQuantity fromValue(final String value) {
			final BomUnitQuantity constant = CONSTANTS.get(value);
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
