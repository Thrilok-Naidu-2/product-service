package com.marksandspencer.extractor.domain.kafka;

import com.marksandspencer.extractor.domain.persistence.DeliveryMethodEnums;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductGroups;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales;
import com.marksandspencer.extractor.enums.BomUnitQuantityEnum;
import com.marksandspencer.extractor.enums.HazardousMaterialDescriptionEnum;
import com.marksandspencer.extractor.enums.PriceBandCategory;
import com.marksandspencer.extractor.enums.RecordTypeEnum;
import com.marksandspencer.extractor.enums.RecordTypeDescriptionEnum;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductConstants {

    public static final Map<String, ProductEnums.ProductCategory> productCategoryMap;

    public static final Map<String, ProductEnums.ProductType> productTypeMap;

    public static final Map<String, ProductGroups.OrderType> orderTypeMap;

    public static final Map<String, ProductEnums.AssortmentListType> assortmentListTypeMap;

    public static final Map<String, PriceBandCategory> priceBandCatMap;

    public static final Map<String, String> iso2DigitCountryCodeMap;

    public static final Map<String, ProductEnums.DemandPlanningStatus> demandPlanningStatusMap;

    public static final Map<String, StoreDisplaySales.DisplayMethod> displayMethodMap;

    public static final Map<String, ProductEnums.BoxedHanging> boxedHangingMap;

    public static final Map<String, BomUnitQuantityEnum> bomUnitQuantityMap;

    public static final List<String> STATUS_CODES_AVAILABLE = new ArrayList<>(Arrays.asList("03", "04", "05", "06", "07"));

    public static final List<String> STATUS_CODES_DELETE = new ArrayList<>(Collections.singletonList("08"));

    public static final Map<String, ProductEnums.CatchweightType> catchweightTypeMap;

    public static final String VALID_SITE_PREFIX = "Z1";

    public static final String HOSP_STK_MOVE_TYPE_CODE_AUTOMATIC = "S";

    public static final String HOSP_STK_MOVE_TYPE_CODE_MANUAL = "G";

    public static final Map<String, DeliveryMethodEnums.DeliveryType> deliveryMethodDescMap;

    public static final Map<String, DeliveryMethodEnums.FutureDeliveryType> futureDeliveryMethodDescMap;

    public static final Map<String, ProductEnums.BaseTradeItemFormat> baseTradeItemFormatMap;

    public static final Map<String, HazardousMaterialDescriptionEnum> hazardousMaterialDescriptionMap;

    public static final Map<String, RecordTypeDescriptionEnum> recordTypeDescriptionEnumMap;

    public static final Map<String, RecordTypeEnum> recordTypeEnumMap;

    static {
        final Map<String, DeliveryMethodEnums.FutureDeliveryType> futureDeliveryMethodDesc = new HashMap<>();
        futureDeliveryMethodDesc.put("A", DeliveryMethodEnums.FutureDeliveryType.AMBIENT);
        futureDeliveryMethodDesc.put("B", DeliveryMethodEnums.FutureDeliveryType.REPLENISHMENT2);
        futureDeliveryMethodDesc.put("C", DeliveryMethodEnums.FutureDeliveryType.COLDCHAIN);
        futureDeliveryMethodDesc.put("D", DeliveryMethodEnums.FutureDeliveryType.DIRECTVIADEPOT2);
        futureDeliveryMethodDesc.put("F", DeliveryMethodEnums.FutureDeliveryType.FROZEN);
        futureDeliveryMethodDesc.put("G", DeliveryMethodEnums.FutureDeliveryType.HORTAMBIENT);
        futureDeliveryMethodDesc.put("H", DeliveryMethodEnums.FutureDeliveryType.DIRECTVIADEPOT);
        futureDeliveryMethodDesc.put("L", DeliveryMethodEnums.FutureDeliveryType.LONGLIFEAMBIENT);
        futureDeliveryMethodDesc.put("R", DeliveryMethodEnums.FutureDeliveryType.REPLENISHMENT);
        futureDeliveryMethodDesc.put("S", DeliveryMethodEnums.FutureDeliveryType.PICKANDPACK);
        futureDeliveryMethodDesc.put("T", DeliveryMethodEnums.FutureDeliveryType.ENGLISHMILK);
        futureDeliveryMethodDesc.put("W", DeliveryMethodEnums.FutureDeliveryType.LONGLIFEAMBIENT2);
        futureDeliveryMethodDesc.put("X", DeliveryMethodEnums.FutureDeliveryType.AMBIENTORDERING);
        futureDeliveryMethodDesc.put("Y", DeliveryMethodEnums.FutureDeliveryType.COLDCHAINORDERING);
        futureDeliveryMethodDesc.put("ND", DeliveryMethodEnums.FutureDeliveryType.NOT_DEFINED);
        futureDeliveryMethodDescMap = Collections.unmodifiableMap(futureDeliveryMethodDesc);

        final Map<String, DeliveryMethodEnums.DeliveryType> deliveryMethodDesc = new HashMap<>();
        deliveryMethodDesc.put("A", DeliveryMethodEnums.DeliveryType.AMBIENT);
        deliveryMethodDesc.put("B", DeliveryMethodEnums.DeliveryType.REPLENISHMENT2);
        deliveryMethodDesc.put("C", DeliveryMethodEnums.DeliveryType.COLDCHAIN);
        deliveryMethodDesc.put("D", DeliveryMethodEnums.DeliveryType.DIRECTVIADEPOT2);
        deliveryMethodDesc.put("F", DeliveryMethodEnums.DeliveryType.FROZEN);
        deliveryMethodDesc.put("G", DeliveryMethodEnums.DeliveryType.HORTAMBIENT);
        deliveryMethodDesc.put("H", DeliveryMethodEnums.DeliveryType.DIRECTVIADEPOT);
        deliveryMethodDesc.put("L", DeliveryMethodEnums.DeliveryType.LONGLIFEAMBIENT);
        deliveryMethodDesc.put("R", DeliveryMethodEnums.DeliveryType.REPLENISHMENT);
        deliveryMethodDesc.put("S", DeliveryMethodEnums.DeliveryType.PICKANDPACK);
        deliveryMethodDesc.put("T", DeliveryMethodEnums.DeliveryType.ENGLISHMILK);
        deliveryMethodDesc.put("W", DeliveryMethodEnums.DeliveryType.LONGLIFEAMBIENT2);
        deliveryMethodDesc.put("X", DeliveryMethodEnums.DeliveryType.AMBIENTORDERING);
        deliveryMethodDesc.put("Y", DeliveryMethodEnums.DeliveryType.COLDCHAINORDERING);
        deliveryMethodDesc.put("ND", DeliveryMethodEnums.DeliveryType.NOT_DEFINED);
        deliveryMethodDescMap = Collections.unmodifiableMap(deliveryMethodDesc);

        final Map<String, ProductEnums.ProductCategory> productCategories = new HashMap<String, ProductEnums.ProductCategory>();
        productCategories.put("00", ProductEnums.ProductCategory.SINGLE_ART);
        productCategories.put("01", ProductEnums.ProductCategory.NOT_DEFINED); //"Generic article");
        productCategories.put("02", ProductEnums.ProductCategory.VARIANT_ART);
        productCategories.put("10", ProductEnums.ProductCategory.SALES_SET);
        productCategories.put("11", ProductEnums.ProductCategory.NOT_DEFINED); //"Prepack");
        productCategories.put("12", ProductEnums.ProductCategory.NOT_DEFINED); //"Display");
        productCategories.put("20", ProductEnums.ProductCategory.NOT_DEFINED); //"Merchandise category article");
        productCategories.put("21", ProductEnums.ProductCategory.NOT_DEFINED); //"Hierarchy Article");
        productCategories.put("22", ProductEnums.ProductCategory.NOT_DEFINED); //"Group Article");
        productCategories.put("30", ProductEnums.ProductCategory.NOT_DEFINED); //"Merchandise category reference article");
        productCategoryMap = Collections.unmodifiableMap(productCategories);

        final Map<String, ProductEnums.ProductType> productTypes = new HashMap<>();
        productTypes.put("Z001", ProductEnums.ProductType.FASHION);
        productTypes.put("Z002", ProductEnums.ProductType.HARD_GOODS);
        productTypes.put("Z003", ProductEnums.ProductType.GIFT_CARDS);
        productTypes.put("Z004", ProductEnums.ProductType.PERISHABLES);
        productTypes.put("Z005", ProductEnums.ProductType.FOODS_NON_PERISHABLES);
        productTypes.put("Z006", ProductEnums.ProductType.HOUSEHOLD_GOODS);
        productTypes.put("Z007", ProductEnums.ProductType.PICK_AND_MIX);
        productTypes.put("Z008", ProductEnums.ProductType.RAW_MATERIALS);
        productTypes.put("Z009", ProductEnums.ProductType.MADE_IN_STORE);
        productTypes.put("Z010", ProductEnums.ProductType.FOOD_COUPONS);
        productTypes.put("Z011", ProductEnums.ProductType.GM_DEPT_BUCKET_CODES);
        productTypes.put("Z012", ProductEnums.ProductType.FOOD_NON_STORK);
        productTypes.put("Z013", ProductEnums.ProductType.LAUNCH_PACK);
        productTypes.put("Z014", ProductEnums.ProductType.GIFT_VOUCHERS);
        productTypes.put("Z015", ProductEnums.ProductType.TOP_UP_FOR_MOBILE);
        productTypes.put("Z016", ProductEnums.ProductType.I_TUNES);
        productTypes.put("Z017", ProductEnums.ProductType.NATIONAL_LOTTERY);
        productTypes.put("Z018", ProductEnums.ProductType.GM_COUPONS);
        productTypes.put("Z019", ProductEnums.ProductType.FOOD_BUCKET_CODES);
        productTypes.put("Z020", ProductEnums.ProductType.GM_SERVICE_ARTICLES);
        productTypes.put("Z021", ProductEnums.ProductType.HOSPITALITY_DUMMY_COUPON);
        productTypes.put("Z022", ProductEnums.ProductType.DUMMY_ART_FOR_ART_HIERAR);
        productTypes.put("Z023", ProductEnums.ProductType.FURNITURE_SUNDRY_ARTICLES);
        productTypes.put("Z024", ProductEnums.ProductType.CUSTOM_FURNITURE_ARTICLES);
        productTypes.put("Z025", ProductEnums.ProductType.CONSIGNMENT);
        productTypes.put("ZDIN", ProductEnums.ProductType.SERVICE);
        productTypes.put("ZN01", ProductEnums.ProductType.NON_MERCHANDISE_STOCKED);
        productTypes.put("ZN03", ProductEnums.ProductType.EMPTIES);
        productTypes.put("ZN04", ProductEnums.ProductType.CARTON_IDS_PACKAGING);
        productTypes.put("ZN05", ProductEnums.ProductType.PACKAGING_MAT_FOR_EDC_OR_NDC);
        productTypes.put("ZN06", ProductEnums.ProductType.CONSUMABLES);
        productTypes.put("ZREF", ProductEnums.ProductType.REFERENCE_ARTICLE);
        productTypeMap = Collections.unmodifiableMap(productTypes);

        final Map<String, ProductGroups.OrderType> orderTypes = new HashMap<>();
        orderTypes.put("N", ProductGroups.OrderType.NORMAL);
        orderTypes.put("D", ProductGroups.OrderType.DEPOSIT_PAID);
        orderTypes.put("P", ProductGroups.OrderType.PERSONALISED_CAKE);
        orderTypes.put("M", ProductGroups.OrderType.MADE_TO_MEASURE);
        orderTypes.put("01", ProductGroups.OrderType.MTO_FURNITURE);
        orderTypes.put("02", ProductGroups.OrderType.FLOWERS);
        orderTypes.put("03", ProductGroups.OrderType.HOSPITALITY);
        orderTypes.put("04", ProductGroups.OrderType.ENERGY_PRODUCTS);
        orderTypes.put("05", ProductGroups.OrderType.CHILLED_HAMPERS);
        orderTypeMap = Collections.unmodifiableMap(orderTypes);

        final Map<String, ProductEnums.AssortmentListType> assortmentListTypes = new HashMap<>();
        assortmentListTypes.put("A", ProductEnums.AssortmentListType.C_AND_H);
        assortmentListTypes.put("B", ProductEnums.AssortmentListType.FOODS);
        assortmentListTypes.put("C", ProductEnums.AssortmentListType.OUTLET);
        assortmentListTypeMap = Collections.unmodifiableMap(assortmentListTypes);

        final Map<String, PriceBandCategory> priceBandCategoryHashMapMap = new HashMap<>();
        priceBandCategoryHashMapMap.put("Z1", PriceBandCategory.Z1);
        priceBandCategoryHashMapMap.put("Z2", PriceBandCategory.Z2);
        priceBandCategoryHashMapMap.put("Z3", PriceBandCategory.Z3);
        priceBandCatMap = Collections.unmodifiableMap(priceBandCategoryHashMapMap);

        final Map<String, String> iso2DigitCountryCode = new HashMap<>();
        iso2DigitCountryCode.put("Z102", "GB");
        iso2DigitCountryCode.put("Z106", "IE");
        iso2DigitCountryCode.put("Z113", "FR");
        iso2DigitCountryCode.put("Z117", "NL");
        iso2DigitCountryCode.put("Z139", "BE");
        iso2DigitCountryCodeMap = Collections.unmodifiableMap(iso2DigitCountryCode);

        final Map<String, ProductEnums.DemandPlanningStatus> demandPlanningStatues = new HashMap<>();
        demandPlanningStatues.put("Z1", ProductEnums.DemandPlanningStatus.ACTIVE);
        demandPlanningStatues.put("Z2", ProductEnums.DemandPlanningStatus.INACTIVE);
        demandPlanningStatues.put("ND", ProductEnums.DemandPlanningStatus.NOT_PLANNED);
        demandPlanningStatusMap = Collections.unmodifiableMap(demandPlanningStatues);

        final Map<String, StoreDisplaySales.DisplayMethod> displayMethods = new HashMap<>();
        displayMethods.put("U", StoreDisplaySales.DisplayMethod.UNIT);
        displayMethods.put("S", StoreDisplaySales.DisplayMethod.DISPLAY_PACK);
        displayMethodMap = Collections.unmodifiableMap(displayMethods);

        final Map<String, ProductEnums.CatchweightType> catchweightTypes = new HashMap<>();
        catchweightTypes.put("CW", ProductEnums.CatchweightType.CATCHWEIGHT);
        catchweightTypes.put("LI", ProductEnums.CatchweightType.LOOSE_ITEM);
        catchweightTypes.put("LW", ProductEnums.CatchweightType.LOOSE_WEIGHED);
        catchweightTypes.put("SL", ProductEnums.CatchweightType.SLICED);
        catchweightTypeMap = Collections.unmodifiableMap(catchweightTypes);

        final Map<String, ProductEnums.BoxedHanging> boxedHanging = new HashMap<>();
        boxedHanging.put("Z001", ProductEnums.BoxedHanging.BOXED);
        boxedHanging.put("Z002", ProductEnums.BoxedHanging.HANGING);
        boxedHanging.put("Z003", ProductEnums.BoxedHanging.FREIGHT_BOX_STANDARD_HANGING);
        boxedHanging.put("Z004", ProductEnums.BoxedHanging.STANDARD_BOX_DISPLAY_HANGING);
        boxedHanging.put("Z005", ProductEnums.BoxedHanging.FOODS);
        boxedHangingMap = Collections.unmodifiableMap(boxedHanging);

        final Map<String, BomUnitQuantityEnum> bomUnitQuantity = new HashMap<>();
        bomUnitQuantity.put("P1", BomUnitQuantityEnum.P1);
        bomUnitQuantity.put("EA", BomUnitQuantityEnum.EA);
        bomUnitQuantity.put("GR", BomUnitQuantityEnum.GR);
        bomUnitQuantity.put("ML", BomUnitQuantityEnum.ML);
        bomUnitQuantity.put("POR", BomUnitQuantityEnum.POR);
        bomUnitQuantity.put("ND", BomUnitQuantityEnum.ND);
        bomUnitQuantityMap = Collections.unmodifiableMap(bomUnitQuantity);

        final Map<String, ProductEnums.BaseTradeItemFormat> baseTradeItemFormat = new HashMap<>();
        baseTradeItemFormat.put("EA", ProductEnums.BaseTradeItemFormat.EA);
        baseTradeItemFormat.put("KG", ProductEnums.BaseTradeItemFormat.KGM);
        baseTradeItemFormat.put("L", ProductEnums.BaseTradeItemFormat.LTR);
        baseTradeItemFormatMap = Collections.unmodifiableMap(baseTradeItemFormat);

        final Map<String, HazardousMaterialDescriptionEnum> hazardousMaterialDescription = new HashMap<>();
        hazardousMaterialDescription.put("1263", HazardousMaterialDescriptionEnum.NAIL_POLISH);
        hazardousMaterialDescription.put("1266", HazardousMaterialDescriptionEnum.PERFUME);
        hazardousMaterialDescription.put("1479", HazardousMaterialDescriptionEnum.OXIDISING);
        hazardousMaterialDescription.put("1950", HazardousMaterialDescriptionEnum.AEROSOL);
        hazardousMaterialDescription.put("1973", HazardousMaterialDescriptionEnum.HARMFUL_IRRITANT);
        hazardousMaterialDescription.put("3164", HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE);
        hazardousMaterialDescription.put("3260", HazardousMaterialDescriptionEnum.CORROSIVE);
        hazardousMaterialDescription.put("3481", HazardousMaterialDescriptionEnum.LITHIUM_ION_BATTERIES);
        hazardousMaterialDescriptionMap = Collections.unmodifiableMap(hazardousMaterialDescription);

        final Map<String, RecordTypeDescriptionEnum> recordTypeDescription = new HashMap<>();
        recordTypeDescription.put("COMMODITY CODE", RecordTypeDescriptionEnum.COMMODITY_CODE);
        recordTypeDescription.put("MEURSING CODE", RecordTypeDescriptionEnum.MEURSING_CODE);
        recordTypeDescription.put("EXCISE DUTY CODE", RecordTypeDescriptionEnum.EXCISE_DUTY);
        recordTypeDescriptionEnumMap = Collections.unmodifiableMap(recordTypeDescription);

        final Map<String, RecordTypeEnum> recordType = new HashMap<>();
        recordType.put("TARIFF01", RecordTypeEnum.TARIFF_01);
        recordType.put("TARIFF02", RecordTypeEnum.TARIFF_02);
        recordType.put("TARIFF03", RecordTypeEnum.TARIFF_03);
        recordTypeEnumMap = Collections.unmodifiableMap(recordType);
    }

    public static final String SALES_ORG_UK = "1000";

    public static final String WHOLESALE_DISTRIBUTION_CHANNEL = "01";

    public static final String COUPON_ACCEPTED = "00";

    public static final String SERVICE_WARRANTY_APPLICABLE = "01";

    public static final String UoM_KG = "KG";

    public static final String UoM_EA = "EA";

    public static final String UoM_POR = "POR";

    public static final String UoM_DIS = "DIS";

    public static final String UoM_OUTER = "O0(.*)";

    public static final String UoM_INNER = "I0(.*)";

    public static final String ONE_SIZE = "1SIZE";

    public static final int INTEGER_ONE = 1;

}

/* For INFO Barcode Cats
	Z1         GM UPCs
	Z2         Food UPC
	Z3         Food Short Code
	Z4         M&S EAN 13
	Z5         M&S EAN 13
	Z6         Manufacturer EAN 13
	Z7         Manufacturer EAN 13
	Z8         Manufacturer EAN 13
	Z9         Department UPCs
	ZA        GM Additional UPCs
	ZB         Manufacturer EAN 8
	ZC        Manufacturer EAN 8
	ZD        Manufacturer UPC- A
	ZE         Manufacturer EAN 13
	 */