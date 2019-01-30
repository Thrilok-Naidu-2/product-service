package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;

public class ProductEnums  {

	public enum TextDescType implements EnumCustomConvertable {
		TILL("TILL"),
		LONG("LONG"),
		NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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
			return EnumMapping.getEnum(TextDescType.class, value);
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

	public enum BaseTradeItemFormat implements EnumCustomConvertable {
	    EA("EA"), KGM("KGM"), UNKNOWN(""), NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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

			return EnumMapping.getEnum(BaseTradeItemFormat.class, value);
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

	public enum ProductCategory implements EnumCustomConvertable {
	    SINGLE_ART("SingleArticle"),
	    SALES_SET("SalesSet"),
	    VARIANT_ART("VariantArticle"),
	    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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
			return EnumMapping.getEnum(ProductCategory.class, value);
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

	public enum PeriodIndicatorEnum implements EnumCustomConvertable {
	    H("Hour"),
	    D("Day"),
	    W("Week"),
	    M("Month"),
	    Y("Year"),
	    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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
			return EnumMapping.getEnum(PeriodIndicatorEnum.class, value);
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

	public enum SeasonCode implements EnumCustomConvertable {
	    SP("Spring"),
	    SU("Summer"),
	    AU("Autumn"),
	    WI("Winter"),
	    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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
			return EnumMapping.getEnum(SeasonCode.class, value);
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

	public enum ProductType implements EnumCustomConvertable {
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
	    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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
			return EnumMapping.getEnum(ProductType.class, value);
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

	public enum AssortmentListType implements EnumCustomConvertable {
	    C_AND_H("ClothingAndHome"),
	    FOODS("Foods"),
	    OUTLET("Outlet"),
	    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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
			return EnumMapping.getEnum(AssortmentListType.class, value);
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

	public enum Status  implements EnumCustomConvertable {
		ACTIVE("Active"),
		INACTIVE("Inactive"),
		NOT_PLANNED("NotPlanned"),
		NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

		private String value;

		private static final Map<String, Status> CONSTANTS = new HashMap<String, Status>(4);

		static {
			for (Status c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		Status(final String value) {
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
		public static Status fromValue(final String value) {
			return EnumMapping.getEnum(Status.class, value);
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

	public enum CatchweightType implements EnumCustomConvertable {
		CATCHWEIGHT("Catchweight"),
		LOOSE_ITEM("LooseItem"),
		LOOSE_WEIGHED("LooseWeighed"),
		SLICED("Sliced"),
		NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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
			return EnumMapping.getEnum(CatchweightType.class, value);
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

	public enum ColourChart implements EnumCustomConvertable {
		MANDS("MandS"),
		NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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
			return EnumMapping.getEnum(ColourChart.class, value);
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

	public enum BoxedHanging implements EnumCustomConvertable {
		BOXED("Boxed"),
		HANGING("Hanging"),
		FREIGHT_BOX_STANDARD_HANGING("FreightBoxStandardHanging"),
		STANDARD_BOX_DISPLAY_HANGING("StandardBoxDisplayHanging"),
		FOODS("Foods"),
		NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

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
			return EnumMapping.getEnum(BoxedHanging.class, value);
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
