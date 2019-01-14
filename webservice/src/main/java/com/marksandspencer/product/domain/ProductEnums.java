package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;

public class ProductEnums {

	public static final String NOT_DEFINED = LoggingConstants.STRING_NOT_DEFINED;

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum BaseTradeItemFormat {
	    EA("EA"), KGM("KGM"), UNKNOWN(""), NOT_DEFINED(ProductEnums.NOT_DEFINED), LITRE("LITRE");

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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum Status {
		ACTIVE("Active"),
		INACTIVE("Inactive"),
		NOT_PLANNED("NotPlanned"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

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
			final Status constant = CONSTANTS.get(value);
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum CatchweightType {
		CATCHWEIGHT("Catchweight"),
		LOOSE_ITEM("LooseItem"),
		LOOSE_WEIGHED("LooseWeighed"),
		SLICED("Sliced"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum Barcodes {
		upc("upc"),
		shortCode("shortCode"),
		ean13("ean13"),
		ean8("ean8"),
		upcA("upcA"),
        empty("");
        private String value;

		private static final Map<String, Barcodes> CONSTANTS = new HashMap<String, Barcodes>();

		static {
			for (Barcodes c : values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		Barcodes(final String value) {
			this.value = value;
		}

		/**
		 * Map the string values of Barcodes types to the enum.
		 *
		 * @param value
		 * 		string name of the state
		 * @return State enum matching the Barcodes type
		 */
		@JsonCreator
		public static Barcodes fromValue(final String value) {
			final Barcodes constant = CONSTANTS.get(value);
            System.out.println("constant......" + constant);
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
			return this.value;
		}
	}
}
