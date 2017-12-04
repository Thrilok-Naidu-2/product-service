package com.marksandspencer.extractor.domain.kafka;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductGroups;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductConstants {

    public static final Map<String, String> productCategoryMap;

    public static final Map<String, Product.ProductType> productTypeMap;

    public static final Map<String, ProductGroups.OrderType> orderTypeMap;

    public static final Map<String, StoreDisplaySales.DisplayMethod> displayMethodMap;

    public static final Map<String, Product.AssortmentListType> assortmentListTypeMap;

    public static final Map<String, String> demandPlanningCountryMap;

    public static final Map<String, Product.DemandPlanning.Status> demandPlanningStatusMap;

    public static final List<String> STATUS_CODES_AVAILABLE = new ArrayList<>(Arrays.asList("03", "04", "05", "06", "07"));

    static {

        final Map<String, String> productCategories = new HashMap<String, String>();
        productCategories.put("00", Product.ProductCategory.SINGLE_ART.getValue());
        productCategories.put("01", "Generic article");
        productCategories.put("02", Product.ProductCategory.VARIANT_ART.getValue());
        productCategories.put("10", Product.ProductCategory.SALES_SET.getValue());
        productCategories.put("11", "Prepack");
        productCategories.put("12", "Display");
        productCategories.put("20", "Merchandise category article");
        productCategories.put("21", "Hierarchy Article");
        productCategories.put("22", "Group Article");
        productCategories.put("30", "Merchandise category reference article");
        productCategoryMap = Collections.unmodifiableMap(productCategories);

        final Map<String, Product.ProductType> productTypes = new HashMap<>();
        productTypes.put("Z001", Product.ProductType.FASHION);
        productTypes.put("Z002", Product.ProductType.HARD_GOODS);
        productTypes.put("Z003", Product.ProductType.GIFT_CARDS);
        productTypes.put("Z004", Product.ProductType.PERISHABLES);
        productTypes.put("Z005", Product.ProductType.FOODS_NON_PERISHABLES);
        productTypes.put("Z006", Product.ProductType.HOUSEHOLD_GOODS);
        productTypes.put("Z007", Product.ProductType.PICK_AND_MIX);
        productTypes.put("Z008", Product.ProductType.RAW_MATERIALS);
        productTypes.put("Z009", Product.ProductType.MADE_IN_STORE);
        productTypes.put("Z010", Product.ProductType.FOOD_COUPONS);
        productTypes.put("Z011", Product.ProductType.GM_DEPT_BUCKET_CODES);
        productTypes.put("Z012", Product.ProductType.FOOD_NON_STORK);
        productTypes.put("Z013", Product.ProductType.LAUNCH_PACK);
        productTypes.put("Z014", Product.ProductType.GIFT_VOUCHERS);
        productTypes.put("Z015", Product.ProductType.TOP_UP_FOR_MOBILE);
        productTypes.put("Z016", Product.ProductType.I_TUNES);
        productTypes.put("Z017", Product.ProductType.NATIONAL_LOTTERY);
        productTypes.put("Z018", Product.ProductType.GM_COUPONS);
        productTypes.put("Z019", Product.ProductType.FOOD_BUCKET_CODES);
        productTypes.put("Z020", Product.ProductType.GM_SERVICE_ARTICLES);
        productTypes.put("Z021", Product.ProductType.HOSPITALITY_DUMMY_COUPON);
        productTypes.put("Z022", Product.ProductType.DUMMY_ART_FOR_ART_HIERAR);
        productTypes.put("Z023", Product.ProductType.FURNITURE_SUNDRY_ARTICLES);
        productTypes.put("ZDIN", Product.ProductType.SERVICE);
        productTypes.put("ZN01", Product.ProductType.NON_MERCHANDISE_STOCKED);
        productTypes.put("ZN03", Product.ProductType.EMPTIES);
        productTypes.put("ZN04", Product.ProductType.CARTON_IDS_PACKAGING);
        productTypes.put("ZN05", Product.ProductType.PACKAGING_MAT_FOR_EDC_OR_NDC);
        productTypes.put("ZN06", Product.ProductType.CONSUMABLES);
        productTypes.put("ZREF", Product.ProductType.REFERENCE_ARTICLE);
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

        final Map<String, Product.AssortmentListType> assortmentListTypes = new HashMap<>();
        assortmentListTypes.put("A", Product.AssortmentListType.C_AND_H);
        assortmentListTypes.put("B", Product.AssortmentListType.FOODS);
        assortmentListTypes.put("C", Product.AssortmentListType.OUTLET);
        assortmentListTypeMap = Collections.unmodifiableMap(assortmentListTypes);

        final Map<String, String> demandPlanningCountries = new HashMap<>();
        demandPlanningCountries.put("Z102", "GB");
        demandPlanningCountries.put("Z106", "IE");
        demandPlanningCountries.put("Z113", "FR");
        demandPlanningCountries.put("Z117", "NL");
        demandPlanningCountries.put("Z139", "BE");
        demandPlanningCountryMap = Collections.unmodifiableMap(demandPlanningCountries);

        final Map<String, Product.DemandPlanning.Status> demandPlanningStatues = new HashMap<>();
        demandPlanningStatues.put("Z1", Product.DemandPlanning.Status.ACTIVE);
        demandPlanningStatues.put("Z2", Product.DemandPlanning.Status.INACTIVE);
        demandPlanningStatues.put("ND", Product.DemandPlanning.Status.NOT_PLANNED);
        demandPlanningStatusMap = Collections.unmodifiableMap(demandPlanningStatues);

        final Map<String, StoreDisplaySales.DisplayMethod> displayMethods = new HashMap<>();
        displayMethods.put("1", StoreDisplaySales.DisplayMethod.UNIT);
        displayMethods.put("2", StoreDisplaySales.DisplayMethod.DISPLAY_PACK);
        displayMethodMap = Collections.unmodifiableMap(displayMethods);

    }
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
