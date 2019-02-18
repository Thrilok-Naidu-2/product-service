package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

public class ProductEnums {

	public static final String NOT_DEFINED = LoggingConstants.STRING_NOT_DEFINED;

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum TextDescType implements EnumCustomConvertable {
		TILL("TILL"),
		LONG("LONG"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		private static final Map<String, TextDescType> CONSTANTS = new HashMap<String, TextDescType>(3);

		TextDescType(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(TextDescType.class,
					stream(TextDescType.values()).collect(toMap(TextDescType::value, Function.identity())));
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum BaseTradeItemFormat implements EnumCustomConvertable {
	    EA("EA"), KGM("KGM"), UNKNOWN(""), NOT_DEFINED(ProductEnums.NOT_DEFINED), LTR("LTR");

	    private String value;

		BaseTradeItemFormat(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(BaseTradeItemFormat.class,
					stream(BaseTradeItemFormat.values()).collect(toMap(BaseTradeItemFormat::value, Function.identity())));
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum ProductCategory implements EnumCustomConvertable {
	    SINGLE_ART("SingleArticle"),
	    SALES_SET("SalesSet"),
	    VARIANT_ART("VariantArticle"),
	    NOT_DEFINED(ProductEnums.NOT_DEFINED);

	    private String value;
		ProductCategory(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(ProductCategory.class,
					stream(ProductCategory.values()).collect(toMap(ProductCategory::value, Function.identity())));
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum PeriodIndicatorEnum implements EnumCustomConvertable {
	    H("Hour"),
	    D("Day"),
	    W("Week"),
	    M("Month"),
	    Y("Year"),
	    NOT_DEFINED(ProductEnums.NOT_DEFINED);

	    private String value;

		PeriodIndicatorEnum(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(PeriodIndicatorEnum.class,
					stream(PeriodIndicatorEnum.values()).collect(toMap(PeriodIndicatorEnum::value, Function.identity())));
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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
	    NOT_DEFINED(ProductEnums.NOT_DEFINED);

	    private String value;

		ProductType(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(ProductType.class,
					stream(ProductType.values()).collect(toMap(ProductType::value, Function.identity())));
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum AssortmentListType implements EnumCustomConvertable {
	    C_AND_H("ClothingAndHome"),
	    FOODS("Foods"),
	    OUTLET("Outlet"),
	    NOT_DEFINED(ProductEnums.NOT_DEFINED);

	    private String value;

		AssortmentListType(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(AssortmentListType.class,
					stream(AssortmentListType.values()).collect(toMap(AssortmentListType::value, Function.identity())));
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum Status implements EnumCustomConvertable {
		ACTIVE("Active"),
		INACTIVE("Inactive"),
		NOT_PLANNED("NotPlanned"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		Status(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(Status.class,
					stream(Status.values()).collect(toMap(Status::value, Function.identity())));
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum CatchweightType implements EnumCustomConvertable {
		CATCHWEIGHT("Catchweight"),
		LOOSE_ITEM("LooseItem"),
		LOOSE_WEIGHED("LooseWeighed"),
		SLICED("Sliced"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		CatchweightType(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(CatchweightType.class,
					stream(CatchweightType.values()).collect(toMap(CatchweightType::value, Function.identity())));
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum ColourChart implements EnumCustomConvertable {
		MANDS("MandS"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;

		ColourChart(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(ColourChart.class,
					stream(ColourChart.values()).collect(toMap(ColourChart::value, Function.identity())));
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum BoxedHanging implements EnumCustomConvertable {
		BOXED("Boxed"),
		HANGING("Hanging"),
		FREIGHT_BOX_STANDARD_HANGING("FreightBoxStandardHanging"),
		STANDARD_BOX_DISPLAY_HANGING("StandardBoxDisplayHanging"),
		FOODS("Foods"),
		NOT_DEFINED(ProductEnums.NOT_DEFINED);

		private String value;


		BoxedHanging(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(BoxedHanging.class,
					stream(BoxedHanging.values()).collect(toMap(BoxedHanging::value, Function.identity())));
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

	@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
	public enum Barcodes implements EnumCustomConvertable {
		upc("upc"),
		shortCode("shortCode"),
		ean13("ean13"),
		ean8("ean8"),
		upcA("upcA"),
        empty("");
        private String value;

		Barcodes(final String value) {
			this.value = value;
		}

		static {
			EnumMapping.CONSTANTS.put(Barcodes.class,
					stream(Barcodes.values()).collect(toMap(Barcodes::value, Function.identity())));
		}

		/**
		 * Map the string values of Barcode type to the enum.
		 *
		 * @param value
		 * 		string name of the barcode type
		 * @return State enum matching the barcode type
		 */
		@JsonCreator
		public static Barcodes fromValue(final String value) {
			return EnumMapping.getEnum(Barcodes.class, value);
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
