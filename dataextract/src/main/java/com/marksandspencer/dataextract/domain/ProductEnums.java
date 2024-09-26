package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toMap;

public class ProductEnums  {

    public enum TextDescType implements EnumCustomConvertable {
        TILL("TILL"),
        LONG("LONG"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

        private String value;

        static {
            EnumMapping.CONSTANTS.put(ProductEnums.TextDescType.class,
                    stream(ProductEnums.TextDescType.values()).collect(toMap(ProductEnums.TextDescType::value, Function.identity())));

        }


        TextDescType(final String value) {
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

        static {
            EnumMapping.CONSTANTS.put(ProductEnums.BaseTradeItemFormat.class,
                    stream(ProductEnums.BaseTradeItemFormat.values()).collect(toMap(ProductEnums.BaseTradeItemFormat::value, Function.identity())));
        }

        BaseTradeItemFormat(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of BaseTradeItemFormat types to the enum.
         *
         * @param value
         *         string name of the state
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
            EnumMapping.CONSTANTS.put(ProductEnums.ProductCategory.class,
                    stream(ProductEnums.ProductCategory.values()).collect(toMap(ProductEnums.ProductCategory::value, Function.identity())));
        }

        ProductCategory(final String value) {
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


        static {

            EnumMapping.CONSTANTS.put(ProductEnums.PeriodIndicatorEnum.class,
                    stream(ProductEnums.PeriodIndicatorEnum.values()).collect(toMap(ProductEnums.PeriodIndicatorEnum::value, Function.identity())));
        }

        PeriodIndicatorEnum(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of PeriodIndicatorEnum types to the enum.
         *
         * @param value
         *         string name of the state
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

        static {

            EnumMapping.CONSTANTS.put(ProductEnums.SeasonCode.class,
                    stream(ProductEnums.SeasonCode.values()).collect(toMap(ProductEnums.SeasonCode::value, Function.identity())));
        }

        SeasonCode(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of SeasonCode to the enum.
         *
         * @param value
         *         string name of the SeasonCode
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
        CUSTOM_FURNITURE_ARTICLES("CustomFurnitureArticles"),
            CONSIGNMENT("Consignment"),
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

        static {

            EnumMapping.CONSTANTS.put(ProductEnums.ProductType.class,
                    stream(ProductEnums.ProductType.values()).collect(toMap(ProductEnums.ProductType::value, Function.identity())));

        }

        ProductType(final String value) {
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


        static {
            EnumMapping.CONSTANTS.put(ProductEnums.AssortmentListType.class,
                    stream(ProductEnums.AssortmentListType.values()).collect(toMap(ProductEnums.AssortmentListType::value, Function.identity())));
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

        static {
            EnumMapping.CONSTANTS.put(ProductEnums.Status.class,
                    stream(ProductEnums.Status.values()).collect(toMap(ProductEnums.Status::value, Function.identity())));

        }

        Status(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of DemandPlanningStatus types to the enum.
         *
         * @param value
         *         string name of the state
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

        static {
            EnumMapping.CONSTANTS.put(ProductEnums.CatchweightType.class,
                    stream(ProductEnums.CatchweightType.values()).collect(toMap(ProductEnums.CatchweightType::value, Function.identity())));

        }

        CatchweightType(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of CatchweightType types to the enum.
         *
         * @param value
         *         string name of the catchweightType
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

        static {
            EnumMapping.CONSTANTS.put(ProductEnums.ColourChart.class,
                    stream(ProductEnums.ColourChart.values()).collect(toMap(ProductEnums.ColourChart::value, Function.identity())));

        }

        ColourChart(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of ColourChart types to the enum.
         *
         * @param value
         *         string name of the state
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

        static {
            EnumMapping.CONSTANTS.put(ProductEnums.BoxedHanging.class,
                    stream(ProductEnums.BoxedHanging.values()).collect(toMap(ProductEnums.BoxedHanging::value, Function.identity())));
        }

        BoxedHanging(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of BoxedHanging types to the enum.
         *
         * @param value
         *         string name of the state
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

    public enum HazardousMaterialDescription implements EnumCustomConvertable {
        NAIL_POLISH_CLASS_3("Nail Polish Class 3"),
        PERFUME_CLASS_3("Perfume Class 3"),
        OXIDISING("Oxidising"),
        AEROSOL("Aerosol"),
        HARMFUL_OR_IRRITANT("Harmful / Irritant"),
        HIGHLY_FLAMMABLE("Highly Flammable"),
        CORROSIVE("Corrosive"),
        LITHIUM_ION_BATTERIES("Lithium Ion batteries"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

        private String value;

        static {
            EnumMapping.CONSTANTS.put(ProductEnums.HazardousMaterialDescription.class,
                    stream(ProductEnums.HazardousMaterialDescription.values()).collect(toMap(ProductEnums.HazardousMaterialDescription::value, Function.identity())));
        }

        HazardousMaterialDescription(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of HazardousMaterialDescription types to the enum.
         *
         * @param value
         *         string name of the state
         * @return State enum matching the HazardousMaterialDescription type
         */
        @JsonCreator
        public static HazardousMaterialDescription fromValue(final String value) {
            return EnumMapping.getEnum(HazardousMaterialDescription.class, value);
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
