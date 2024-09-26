package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.BillOfMaterial;
import com.marksandspencer.product.domain.Colour;
import com.marksandspencer.product.domain.ColourDescription;
import com.marksandspencer.product.domain.Customs;
import com.marksandspencer.product.domain.DeliveryData;
import com.marksandspencer.product.domain.DeliveryMethodEnums;
import com.marksandspencer.product.domain.FreshChilled;
import com.marksandspencer.product.domain.Group;
import com.marksandspencer.product.domain.Hierarchies;
import com.marksandspencer.product.domain.LegacySize;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductDescription;
import com.marksandspencer.product.domain.ProductEnums;
import com.marksandspencer.product.domain.ProductGroups;
import com.marksandspencer.product.domain.ProductListing;
import com.marksandspencer.product.domain.ProductProperties;
import com.marksandspencer.product.domain.ProductRestrictions;
import com.marksandspencer.product.domain.Season;
import com.marksandspencer.product.domain.StoreDisplaySales;
import com.marksandspencer.product.domain.StrokeDescription;
import com.marksandspencer.product.domain.Tariff;
import com.marksandspencer.product.domain.Tariffs;
import com.marksandspencer.product.domain.Tax;
import com.marksandspencer.product.domain.Version;
import com.marksandspencer.product.domain.projections.ProductWithBom;
import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
import com.marksandspencer.product.domain.wrappers.response.GroupList;
import com.marksandspencer.product.domain.wrappers.response.ProductWithDeliveryDataList;
import com.marksandspencer.product.enums.BomUnitQuantityEnum;
import com.marksandspencer.product.enums.HazardousMaterialDescriptionEnum;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class ProductFactory {

    private static final String DEFAULT_PRODUCT_ID = "1234";

    private static final String DEFAULT_PRODUCT_ID_2 = "5678";

    private static final String PRICE_BAND_CATEGORY = "Good";

    private static final String COLOUR_CODE = "Y0";

    private static final String TIMESTAMP_FORMAT = "yyyy-mm-dd hh:mm:ss";

    private static final String DATE_FORMAT = "yyyy-mm-dd";

    private static final String DEFAULT_LANGUAGE = "EN";

    private static final String DEFAULT_LANGUAGE_FR = "FR";

    private static final String DELIVERY_MODE = "A";

    private static final String UNITS_OF_VOLUME = "MQ";

    private static final String HAZARDOUS_MATERIAL_NO = "3164";

    private static final HazardousMaterialDescriptionEnum HAZARDOUS_MATERIAL_DESCRIPTION = HazardousMaterialDescriptionEnum.HIGHLY_FLAMMABLE;

    private static final String BRAND_ID = "009";

    private static final String BRAND_DESC = "adored";

    private static final String COUNTRY_CODE = "GB";

    private static final String FUNCTION = "005";

    private static final String TARIFF_CODE = "2018383838383";

    private static LocalDate START_DATE = LocalDate.parse("2020-09-08");

    private static LocalDate END_DATE = LocalDate.parse("2020-09-09");

    /**
     * Create a mock list of products.
     *
     * @return list of mocked products
     */
    public static PageImpl<ProductListing> getProductList() {

        final List<ProductListing> productListings  = new ArrayList<>();

        final ProductListing list_one = new ProductListing();
        list_one.setProductId("1234");
        final ProductDescription description_one = new ProductDescription();
        description_one.setTextDesc("Lovely black dress");
        description_one.setTextDescType(ProductEnums.TextDescType.LONG);
        description_one.setTextLanguage(DEFAULT_LANGUAGE);
        final List<ProductDescription> descriptionList_one = new ArrayList<>();
        descriptionList_one.add(description_one);
        list_one.setProductDescriptions(descriptionList_one);
        list_one.setProductType(ProductEnums.ProductType.FASHION);
        list_one.setLastUpdatedSource(Instant.now().truncatedTo(ChronoUnit.MILLIS));
        final Product.Barcodes barcodes_one = new Product.Barcodes();
        barcodes_one.setUpc("06478637");
        list_one.setBarcodes(barcodes_one);
        list_one.setStrokeNumber("1137");
        list_one.setPriceBandCategoryDesc("Good");
        list_one.setColourCode(COLOUR_CODE);

        final ProductListing list_two = new ProductListing();
        list_two.setProductId("78945");
        final ProductDescription description_two = new ProductDescription();
        description_two.setTextDesc("Suave blue trousers");
        description_two.setTextDescType(ProductEnums.TextDescType.LONG);
        description_two.setTextLanguage(DEFAULT_LANGUAGE_FR);
        final List<ProductDescription> descriptionList_two = new ArrayList<>();
        descriptionList_two.add(description_two);
        list_two.setProductDescriptions(descriptionList_two);
        list_two.setProductType(ProductEnums.ProductType.FASHION);
        list_two.setLastUpdatedSource(Instant.now().truncatedTo(ChronoUnit.MILLIS));
        final Product.Barcodes barcodes_two = new Product.Barcodes();
        barcodes_two.setUpc("06478638");
        list_two.setBarcodes(barcodes_two);
        list_two.setStrokeNumber("1138");
        list_two.setColourCode("Y1");

        productListings.add(list_one);
        productListings.add(list_two);

        final PageImpl<ProductListing> pageProductListings;
        Pageable pageable = PageRequest.of(0, 10);
        pageProductListings = new PageImpl<>(productListings, pageable, 1);

        return pageProductListings;
    }

    public static List<ProductListing> getProductListNoPage() {

        final List<ProductListing> productListings  = new ArrayList<>();

        final ProductListing list_one = new ProductListing();
        list_one.setProductId("1234");
        final ProductDescription description_one = new ProductDescription();
        description_one.setTextDesc("Lovely black dress");
        description_one.setTextDescType(ProductEnums.TextDescType.LONG);
        description_one.setTextLanguage(DEFAULT_LANGUAGE);
        final List<ProductDescription> descriptionList_one = new ArrayList<>();
        descriptionList_one.add(description_one);
        list_one.setProductDescriptions(descriptionList_one);
        list_one.setProductType(ProductEnums.ProductType.FASHION);
        list_one.setLastUpdatedSource(Instant.now().truncatedTo(ChronoUnit.MILLIS));
        final Product.Barcodes barcodes_one = new Product.Barcodes();
        barcodes_one.setUpc("06478637");
        list_one.setBarcodes(barcodes_one);
        list_one.setStrokeNumber("1137");
        list_one.setColourCode(COLOUR_CODE);

        final ProductListing list_two = new ProductListing();
        list_two.setProductId("78945");
        final ProductDescription description_two = new ProductDescription();
        description_two.setTextDesc("Suave blue trousers");
        description_two.setTextDescType(ProductEnums.TextDescType.LONG);
        description_two.setTextLanguage(DEFAULT_LANGUAGE_FR);
        final List<ProductDescription> descriptionList_two = new ArrayList<>();
        descriptionList_two.add(description_two);
        list_two.setProductDescriptions(descriptionList_two);
        list_two.setProductType(ProductEnums.ProductType.FASHION);
        list_two.setLastUpdatedSource(Instant.now().truncatedTo(ChronoUnit.MILLIS));
        final Product.Barcodes barcodes_two = new Product.Barcodes();
        barcodes_two.setUpc("06478638");
        list_two.setBarcodes(barcodes_two);
        list_two.setStrokeNumber("1138");
        list_two.setColourCode("Y1");

        productListings.add(list_one);
        productListings.add(list_two);

        final List<ProductListing> pageProductListings;
        pageProductListings = new ArrayList<>(productListings);

        return pageProductListings;
    }

    public static List<Product> getProductsList() {
        final List<Product> list = new ArrayList<>();
        list.add(getProduct(DEFAULT_PRODUCT_ID));
        list.add(getProduct("5678"));
        return list;
    }

    public static PageImpl<Product> getPageProductsList() {
        final List<Product> list = new ArrayList<>();
        list.add(getProduct(DEFAULT_PRODUCT_ID));
        list.add(getProduct("5678"));
        return new PageImpl<>(list);
    }

    private static List<String> getProductIdList(final String prefix) {
        final List<String> productIds = new ArrayList<>();
        productIds.add(prefix + "0");
        productIds.add(prefix + "1");
        return productIds;
    }

    public static List<Group> getGroups() {
        final List<Group> groupList = new ArrayList<>();

        final Group group1 = new Group();
        group1.setGrouping("strokeNumber");
        group1.setGroup("1111");
        group1.setProductIds(getProductIdList(DEFAULT_PRODUCT_ID));

        final Group group2 = new Group();
        group2.setGrouping("strokeNumber");
        group2.setGroup("2222");
        group2.setProductIds(getProductIdList(DEFAULT_PRODUCT_ID_2));

        groupList.add(group1);
        groupList.add(group2);

        return groupList;
    }

    private static Group nestGroups(final List<Group> groups, final String group) {
        final Group topLevelGroup = new Group();
        topLevelGroup.setGrouping("strokeNumber");
        topLevelGroup.setNestedGrouping("colourCode");
        topLevelGroup.setGroup(group);
        topLevelGroup.setNestedGroups(groups);
        return topLevelGroup;
    }

    public static List<Group> getNestedGroups() {
        final List<Group> groupList = getGroups();
        final List<Group> nestedGroupList = new ArrayList<>();
        nestedGroupList.add(nestGroups(groupList, COLOUR_CODE));
        nestedGroupList.add(nestGroups(groupList, "Y1"));
        return nestedGroupList;
    }

    public static GroupList getGroupList() {
        final List<Group> groupList = getGroups();
        return new GroupList(groupList, "strokeNumber");
    }

    public static GroupList getNestedGroupList() {
        final List<Group> nestedGroupList = getNestedGroups();
        return new GroupList(nestedGroupList, "colourCode");
    }

    /**
     * Default Product.
     *
     * @return default mock product object
     */
    public static Product getProduct() {
        return getProduct(DEFAULT_PRODUCT_ID);
    }

    /**
     * The fields of Product with mock data added in.
     *
     * @return mocked product object
     */

    private static Product getProduct(final String productId) {
        final Product product = new Product();
        product.setProductId(productId);
        final ProductDescription description_1 = new ProductDescription();
        description_1.setTextDesc("Flared trousers");
        description_1.setTextDescType(ProductEnums.TextDescType.LONG);
        description_1.setTextLanguage(DEFAULT_LANGUAGE);
        final ProductDescription description_2 = new ProductDescription();
        description_2.setTextDescType(ProductEnums.TextDescType.TILL);
        description_2.setTextDesc("Fashion");
        description_2.setTextLanguage(DEFAULT_LANGUAGE_FR);
        final List<ProductDescription> descriptionList_1 = new ArrayList<>();
        descriptionList_1.add(description_1);
        descriptionList_1.add(description_2);
        product.setProductDescriptions(descriptionList_1);
        product.setBaseTradeItemFormat(ProductEnums.BaseTradeItemFormat.EA);
        product.setProductCategory(ProductEnums.ProductCategory.SINGLE_ART);
        product.setParentProductId("1-2-1");
        product.setLegacyProductId("06478636");
        product.setMerchandiseCat("Womenswear");
        final Product.Barcodes barcodes_2 = new Product.Barcodes();
        barcodes_2.setUpc("06478638");
        barcodes_2.setEan13("4445615533451");
        barcodes_2.setEan8("12345678");
        barcodes_2.setShortCode("123");
        product.setBarcodes(barcodes_2);
        product.setStatus("05");
        product.setProductType(ProductEnums.ProductType.FASHION);
        product.setStrokeNumber("100");
        product.setHierarchyLevel8("G10-1000T");
        product.setColourCode(COLOUR_CODE);
        product.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        product.setPriceBandCategoryDesc("Good");
        product.setLastUpdatedSource(getFormattedTimestamp());
        final Product.ConsumerInformation consumerInformation = new Product.ConsumerInformation();
        consumerInformation.setAlcoholPercentage(0.0);
        product.setConsumerInformation(consumerInformation);
        product.setBarcodeIndicator(true);
        product.setBrandId(BRAND_ID);
        product.setBrandDesc(BRAND_DESC);
        final Product.Size size =  new Product.Size();
        size.setPrimarySizeDesc("primary");
        size.setPrimarySizePosition(0);
        size.setSecondarySizeDesc("secondary");
        size.setSecondarySizePosition(1);
        product.setSize(size);
        product.setSeason(new Season("Summer", "2017"));
        final Product.ProductLife productLife = new Product.ProductLife();
        productLife.setTotalShelfLife("0");
        productLife.setPeriodIndicator(ProductEnums.PeriodIndicatorEnum.M);
        product.setProductLife(productLife);
        final DeliveryData deliveryData = new DeliveryData();
        deliveryData.setDeliveryMethod(DELIVERY_MODE);

        deliveryData.setDelMethDesc(DeliveryMethodEnums.DeliveryType.AMBIENT);
        deliveryData.setFutureDeliveryMethod("A");
        deliveryData.setFutDelMethDesc(DeliveryMethodEnums.FutureDeliveryType.AMBIENT);

        deliveryData.setFutDelMethDate(LocalDate.of(2016, Month.SEPTEMBER, 27));

        //product.setDeliveryData(deliveryData);
        final List<BillOfMaterial> boms = new ArrayList<>();
        BillOfMaterial bom = new  BillOfMaterial();
        bom.setBomProductId("000000000020001245");
        bom.setQuantity(1.0);
        bom.setUnitQuantity(BomUnitQuantityEnum.POR);
        boms.add(bom);
        product.setBoms(boms);
        final List<Product.DemandPlanning> demandPlanningList = new ArrayList<>(1);
        Product.DemandPlanning demandPlanning = new Product.DemandPlanning();
        demandPlanning.setCountry("IE");
        demandPlanning.setStatus(ProductEnums.Status.ACTIVE);
        demandPlanning.setActivationDate(getFormattedDate());
        demandPlanning.setSalesProfile("2590");
        demandPlanning.setSalesProfileDesc("MEALS");
        demandPlanning.setActiveForOrderingStart(LocalDate.now());
        demandPlanning.setActiveForOrderingEnd(LocalDate.of(9999, Month.DECEMBER, 27));
        demandPlanningList.add(demandPlanning);
        product.setDemandPlanning(demandPlanningList);
        final Version.Barcodes barcodes = new Version.Barcodes();
        Version version = getVersion();
        product.setVersion(Arrays.asList(version));
        ProductGroups groups = new ProductGroups();
        groups.setOrder(ProductGroups.OrderType.NORMAL);
        groups.setHospOrderingGrpID("random");
        product.setGroups(groups);
        setProductTax(product);
        setProductRestrictions(product);
        final List<StrokeDescription> strokeDescriptions = new ArrayList<StrokeDescription>();
        StrokeDescription strokeDescription = new StrokeDescription();
        strokeDescription.setLanguage(DEFAULT_LANGUAGE);
        strokeDescription.setDescription("PANA PTX60 H/THEA");
        strokeDescriptions.add(strokeDescription);
        product.setStrokeDesc(strokeDescriptions);
        final StoreDisplaySales storeDisplaySales = new StoreDisplaySales();
        storeDisplaySales.setDisplayMethod(StoreDisplaySales.DisplayMethod.UNIT);
        storeDisplaySales.setCouponAccepted(true);
        storeDisplaySales.setServiceWarranty(true);
        storeDisplaySales.setHospStkMovementType(StoreDisplaySales.HospStkMoveType.AUTOMATIC);
        product.setStoreDisplaySales(storeDisplaySales);
        final FreshChilled freshChilled = new FreshChilled();
        freshChilled.setTillcard(true);
        freshChilled.setTypeCode(false);
        freshChilled.setCatchweightType(ProductEnums.CatchweightType.CATCHWEIGHT);
        product.setFreshChilled(freshChilled);
        product.setSuspendedDate(LocalDate.of(2016, Month.SEPTEMBER, 27));
        final Customs customs = new Customs();
        customs.setCommodityCode("1904101000");
        final List<Tariffs> tariffsList = new ArrayList<>();
        Tariffs tariffs = new Tariffs();
        tariffs.setCountryCode(COUNTRY_CODE);
        tariffs.setFunction(FUNCTION);
        tariffs.setRecordTypeDescription(ProductEnums.RecordTypeDescription.EXCISEDUTYCODE);
        final List<Tariff> tariffList = new ArrayList<>();
        Tariff tariff = new Tariff();
        tariff.setStartDate(START_DATE);
        tariff.setEndDate(END_DATE);
        tariff.setTariffCode(TARIFF_CODE);
        tariffList.add(tariff);
        tariffs.setTariff(tariffList);
        tariffsList.add(tariffs);
        customs.setTariffs(tariffsList);
        product.setCustoms(customs);
        final ProductProperties productProperties = new ProductProperties();
        productProperties.setSupplyChainType("F02");
        productProperties.setHazardousMaterialNumber(HAZARDOUS_MATERIAL_NO);
        productProperties.setHazardousMaterialDescription(HAZARDOUS_MATERIAL_DESCRIPTION);
        product.setProperties(productProperties);
        setLegacySize(product);
        setColourDetails(product);
        setHierarchies(product);

        return product;
    }

    private static void setProductRestrictions(Product product) {
        final ProductRestrictions productRestrictions = new ProductRestrictions();
        final List<ProductRestrictions.AgeRestriction> ageRestrictionList = new ArrayList<>();
        ProductRestrictions.AgeRestriction ageRestriction = new ProductRestrictions.AgeRestriction();
        ageRestriction.setCountry("BE");
        ageRestriction.setValue(1);
        ageRestrictionList.add(ageRestriction);

        ageRestriction = new ProductRestrictions.AgeRestriction();
        ageRestriction.setCountry("GB");
        ageRestriction.setValue(2);
        ageRestrictionList.add(ageRestriction);

        ageRestriction = new ProductRestrictions.AgeRestriction();
        ageRestriction.setCountry("IE");
        ageRestriction.setValue(0);
        ageRestrictionList.add(ageRestriction);

        ageRestriction = new ProductRestrictions.AgeRestriction();
        ageRestriction.setCountry("FR");
        ageRestriction.setValue(0);
        ageRestrictionList.add(ageRestriction);

        productRestrictions.setAgeRestriction(ageRestrictionList);

        product.setProductRestrictions(productRestrictions);
    }

    private static Version getVersion() {
        final Version.Barcodes barcodes = new Version.Barcodes();
        barcodes.setUpc(Arrays.asList("06478638"));
        barcodes.setEan13(Arrays.asList("4445615533451"));
        barcodes.setEan8(Arrays.asList("12345678"));
        barcodes.setShortCode(Arrays.asList("123"));
        Version version = new Version();
        version.setBarcodes(barcodes);
        version.setVersion(0);
        version.setDepth("360.00");
        version.setHeight("220.00");
        version.setWidth("640.00");
        version.setUnitsOfDimension("mm");
        version.setGrossWeight("5.00");
        version.setUnitNetWeight(55);
        version.setDrainedWeight(33);
        version.setRepStartDate(LocalDate.parse("2014-09-27"));
        version.setRepEndDate(LocalDate.parse("2099-09-27"));
        version.setUnitsOfWeight("KGM");
        version.setVolume("73728000.00");
        version.setUnitsOfVolume(UNITS_OF_VOLUME);
        Version.ComparativePricing comparativePricing = new Version.ComparativePricing();
        comparativePricing.setUnitsOfComparison("MMQ");
        comparativePricing.setValue(Double.valueOf(33));
        version.setComparativePricing(comparativePricing);
        return version;
    }

    public static List<Version> getMultipleVersion() {
        final Version.Barcodes barcodes = new Version.Barcodes();
        final List<Version> versions = new ArrayList<Version>();
        barcodes.setUpc(Arrays.asList("06478639"));
        barcodes.setEan13(Arrays.asList("4445615533451"));
        barcodes.setEan8(Arrays.asList("12345678"));
        barcodes.setShortCode(Arrays.asList("123"));

        Version version = new Version();
        version.setBarcodes(barcodes);
        version.setDepth("360.00");
        version.setHeight("220.00");
        version.setWidth("640.00");
        version.setUnitsOfDimension("mm");
        version.setGrossWeight("5.00");
        version.setUnitNetWeight(55);
        version.setDrainedWeight(33);
        version.setRepStartDate(LocalDate.parse("2014-09-27"));
        version.setRepEndDate(LocalDate.parse("2099-09-27"));
        version.setVersion(0);
        version.setUnitsOfWeight("KGM");
        version.setVolume("73728000.00");
        version.setUnitsOfVolume(UNITS_OF_VOLUME);
        Version.ComparativePricing comparativePricing = new Version.ComparativePricing();
        comparativePricing.setUnitsOfComparison("MMQ");
        comparativePricing.setValue(Double.valueOf(33));
        version.setComparativePricing(comparativePricing);

        versions.add(version);

        version = new Version();
        version.setBarcodes(barcodes);
        version.setDepth("360.00");
        version.setHeight("220.00");
        version.setWidth("640.00");
        version.setUnitsOfDimension("mm");
        version.setGrossWeight("5.00");
        version.setUnitNetWeight(57);
        version.setDrainedWeight(37);
        version.setRepStartDate(LocalDate.parse("2013-09-27"));
        version.setRepEndDate(LocalDate.parse("2099-09-27"));
        version.setVersion(Integer.parseInt("20130927"));
        version.setUnitsOfWeight("KGM");
        version.setVolume("73728000.00");
        version.setUnitsOfVolume(UNITS_OF_VOLUME);
        comparativePricing = new Version.ComparativePricing();
        comparativePricing.setUnitsOfComparison("MMQ");
        comparativePricing.setValue(Double.valueOf(33));
        version.setComparativePricing(comparativePricing);
        versions.add(version);
        return versions;
    }

    private static void setProductTax(Product product) {
        final List<Tax> taxList = new ArrayList<>(1);
        Tax tax = new Tax();
        final String countryGB = "GB";
        final String code = "Code";
        final String one = "1";
        final String categoryMwst = "MWST";
        final String categoryJTX1 = "JTX1";
        tax.setCountry(countryGB);
        tax.setAgencyCode(code);
        tax.setInputTaxIndicator(one);

        Tax.OutputTax outputTaxOne = new Tax.OutputTax();
        outputTaxOne.setOutputTaxType(1);
        outputTaxOne.setCategory(categoryMwst);
        outputTaxOne.setClassification(one);

        Tax.OutputTax outputTaxTwo = new Tax.OutputTax();
        outputTaxTwo.setOutputTaxType(2);
        outputTaxTwo.setCategory(categoryMwst);
        outputTaxTwo.setClassification(one);

        Tax.OutputTax outputTaxThree = new Tax.OutputTax();
        outputTaxThree.setOutputTaxType(3);
        outputTaxThree.setCategory(categoryJTX1);
        outputTaxThree.setClassification(one);

        Tax.OutputTax outputTaxFour = new Tax.OutputTax();
        outputTaxFour.setOutputTaxType(4);
        outputTaxFour.setCategory(categoryJTX1);
        outputTaxFour.setClassification(one);

        List<Tax.OutputTax> outputTaxList = new  ArrayList<Tax.OutputTax>(1);
        outputTaxList.add(outputTaxOne);
        outputTaxList.add(outputTaxTwo);
        outputTaxList.add(outputTaxThree);
        outputTaxList.add(outputTaxFour);
        tax.setOutputTax(outputTaxList);

        final List<Tax.SplitTaxRate> splitTaxRates = new ArrayList<>(1);
        Tax.SplitTaxRate splitTaxRate = new Tax.SplitTaxRate();
        splitTaxRate.setCategoryValue(categoryJTX1);
        splitTaxRate.setClassificationValue(one);
        splitTaxRate.setPercentage(1.0);
        splitTaxRates.add(splitTaxRate);
        tax.setSplitTaxRate(splitTaxRates);

        taxList.add(tax);
        product.setTax(taxList);
    }

    private static void setLegacySize(Product product) {
        final LegacySize legacySize = new LegacySize();
        legacySize.setPrimarySizeIndex(3);
        legacySize.setPrimarySizeRange("P2");
        legacySize.setSecondarySizeIndex(4);
        legacySize.setSecondarySizeRange("S2");
        product.setLegacySize(legacySize);
    }

    private static void setColourDetails(Product product) {
        final List<Colour> colourList = new ArrayList<>();
        final Colour colour = new Colour();
        colour.setChart(ProductEnums.ColourChart.MANDS);
        colour.setCode("Y0");
        final ColourDescription colourDescription = new ColourDescription();
        colourDescription.setDescription("BLACK");
        colourDescription.setLanguage(DEFAULT_LANGUAGE);
        final List<ColourDescription> descriptionList = new ArrayList<>();
        descriptionList.add(colourDescription);
        colour.setDescriptions(descriptionList);
        colourList.add(colour);
        product.setColours(colourList);
    }

    private static void setHierarchies(Product product) {
        final Hierarchies hierarchies = new Hierarchies();
        hierarchies.setMerchandising("Womenswear");
        hierarchies.setProduct("G10-1000T");
        product.setHierarchies(hierarchies);
    }

    private static Instant getFormattedTimestamp() {
        return Instant.now().truncatedTo(ChronoUnit.MILLIS);
    }

    private static LocalDate getFormattedDate() {
        return LocalDate.now();
    }

    public static ProductWithBom getProductBom() {
        return new ProductWithBom(DEFAULT_PRODUCT_ID, getBomList());
    }

    private static List<BillOfMaterial> getBomList() {
        final BillOfMaterial billOfMaterial_1 = new BillOfMaterial();
        billOfMaterial_1.setBomProductId("000000000060120486");
        billOfMaterial_1.setUpc("0012345");
        billOfMaterial_1.setQuantity(2.0);
        billOfMaterial_1.setUnitQuantity(BomUnitQuantityEnum.P1);
        final BillOfMaterial billOfMaterial_2 = new BillOfMaterial();
        billOfMaterial_2.setBomProductId("000000000060120487");
        billOfMaterial_2.setQuantity(3.0);
        billOfMaterial_2.setUnitQuantity(BomUnitQuantityEnum.EA);
        final List<BillOfMaterial> billOfMaterialList = new ArrayList<>(2);
        billOfMaterialList.add(billOfMaterial_1);
        billOfMaterialList.add(billOfMaterial_2);
        return billOfMaterialList;
    }

    public static ProductWithDeliveryData getProductWithDeliveryData() {
        return new ProductWithDeliveryData(DEFAULT_PRODUCT_ID, getDeliveryData());
    }

    private static DeliveryData getDeliveryData() {
        final DeliveryData deliveryData = new DeliveryData();
        deliveryData.setDeliveryMethod(DELIVERY_MODE);
        deliveryData.setDelMethDesc(DeliveryMethodEnums.DeliveryType.AMBIENT);
        deliveryData.setFutureDeliveryMethod("A");
        deliveryData.setFutDelMethDesc(DeliveryMethodEnums.FutureDeliveryType.AMBIENT);
        deliveryData.setFutDelMethDate(LocalDate.parse("2099-01-20"));
        return deliveryData;
    }

    public static ProductWithDeliveryDataList getProductWithDeliveryDataList() {
        final ProductWithDeliveryData deliveryDataOne = new ProductWithDeliveryData(DEFAULT_PRODUCT_ID, getDeliveryData());
        final ProductWithDeliveryData deliveryDataTwo = new ProductWithDeliveryData(DEFAULT_PRODUCT_ID_2, getDeliveryData());
        final List<ProductWithDeliveryData> deliveryDataList = new ArrayList<>(2);
        deliveryDataList.add(deliveryDataOne);
        deliveryDataList.add(deliveryDataTwo);
        return new ProductWithDeliveryDataList(deliveryDataList);
    }

}
