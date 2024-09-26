package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.BillOfMaterial;
import com.marksandspencer.dataextract.domain.Colour;
import com.marksandspencer.dataextract.domain.ColourDescription;
import com.marksandspencer.dataextract.domain.Customs;
import com.marksandspencer.dataextract.domain.FreshChilled;
import com.marksandspencer.dataextract.domain.Hierarchies;
import com.marksandspencer.dataextract.domain.LegacySize;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.ProductEnums;
import com.marksandspencer.dataextract.domain.ProductGroups;
import com.marksandspencer.dataextract.domain.ProductHierarchy;
import com.marksandspencer.dataextract.domain.ProductProperties;
import com.marksandspencer.dataextract.domain.ProductRestrictions;
import com.marksandspencer.dataextract.domain.Season;
import com.marksandspencer.dataextract.domain.StoreDisplaySales;
import com.marksandspencer.dataextract.domain.StrokeDescription;
import com.marksandspencer.dataextract.domain.Supplier;
import com.marksandspencer.dataextract.domain.Tariff;
import com.marksandspencer.dataextract.domain.Tariffs;
import com.marksandspencer.dataextract.domain.Tax;
import com.marksandspencer.dataextract.domain.Version;
import com.marksandspencer.dataextract.enums.BomUnitQuantityEnum;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static java.util.Arrays.asList;


public class ProductFactory {

    private static final String DEFAULT_PRODUCT_ID = "1234";

    private static final List<Product.Description> PRODUCT_DESCRIPTION_LIST = new ArrayList<Product.Description>();

    private static final Customs CUSTOMS = new Customs();

    static {
        Product.Description description = new Product.Description();
        description.setTextDescType(ProductEnums.TextDescType.LONG);
        description.setTextDesc("1136 PANA PTX60 H/THEA Y0, 1SIZE");
        description.setTextLanguage("FR");

        PRODUCT_DESCRIPTION_LIST.add(description);
        CUSTOMS.setCommodityCode("1904101000");
        CUSTOMS.setTariffs(getTariffList());
    }

    private static final ProductEnums.ProductCategory PRODUCT_CATEGORY = ProductEnums.ProductCategory.SINGLE_ART;

    private static final String PARENT_PRODUCT_ID = "1-2-1";

    private static final String LEGACY_PRODUCT_ID = "06478636";

    private static final String MERCHANDISE_CAT = "Womenswear";

    private static final Product.Barcodes BARCODE = new Product.Barcodes();

    private static final Product.Size SIZE = new Product.Size();

    private static final String STATUS = "05";

    private static final String BRAND_ID = "009";

    private static final String BRAND_DESC = "adored";

    private static final String RECORD_TYPE_DESCRIPTION = "ExciseDutyCode";

    private static final ProductEnums.ProductType PRODUCT_TYPE = ProductEnums.ProductType.FASHION;

    private static final String STROKE_NUMBER = "1050";

    private static final String HIERARCHY_LEVEL_8 = "G10-1000T";

    private static final String COLOUR_CODE = "Y0";

    private static final double ALCOHOL_PERCENTAGE = 0.0;

    private static final String ean13 = "0123456701234";

    private static final String ean8 = "12345678";

    private static final String upc = "01234567";

    private static final String shortCode = "1234";

    private static final String upcA = "182289010021";

    private static final LocalDate SUSPENDED_DATE = LocalDate.of(2016, Month.SEPTEMBER, 26);

    private static final LocalDate ACTIVATION_DATE = LocalDate.of(2014, Month.SEPTEMBER, 26);

    public static List<Product> getProductsList() {
        final List<Product> list = new ArrayList<>();
        list.add(ProductFactory.getProduct(DEFAULT_PRODUCT_ID));
        list.add(ProductFactory.getProduct("5678"));
        return list;
    }

    public static Product getDefaultProduct() {
        return ProductFactory.getProduct(DEFAULT_PRODUCT_ID);
    }

    private static Product getProduct(final String productId) {
        final Product product = new Product();
        product.setProductId(productId);
        product.setProductDescriptions(PRODUCT_DESCRIPTION_LIST);
        product.setProductCategory(PRODUCT_CATEGORY);
        product.setParentProductId(PARENT_PRODUCT_ID);
        product.setLegacyProductId(LEGACY_PRODUCT_ID);
        product.setMerchandiseCat(MERCHANDISE_CAT);
        BARCODE.setEan13(ean13);
        BARCODE.setUpc(upc);
        BARCODE.setEan8(ean8);
        BARCODE.setShortCode(shortCode);
        BARCODE.setUpcA(upcA);
        product.setBarcodes(BARCODE);
        product.setStatus(STATUS);
        product.setBrandId(BRAND_ID);
        product.setBrandDesc(BRAND_DESC);
        product.setProductType(PRODUCT_TYPE);
        product.setStrokeNumber(STROKE_NUMBER);
        product.setHierarchyLevel8(HIERARCHY_LEVEL_8);
        product.setColourCode(COLOUR_CODE);
        product.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        product.setLastUpdatedSource(Instant.parse("2019-03-01T07:18:04Z"));
        final Product.DemandPlanning demandPlanning = new Product.DemandPlanning();
        demandPlanning.setActivationDate(ACTIVATION_DATE);
        demandPlanning.setCountry("GB");
        demandPlanning.setStatus(ProductEnums.Status.ACTIVE);
        demandPlanning.setSalesProfile("2590");
        demandPlanning.setSalesProfileDesc("MEALS");
        demandPlanning.setActiveForOrderingStart(LocalDate.of(2017, 12, 22));
        demandPlanning.setActiveForOrderingEnd(LocalDate.of(9999, 12, 23));

        product.setDemandPlanning(Collections.singletonList(demandPlanning));

        final Product.ConsumerInformation consumerInformation = new Product.ConsumerInformation();
        consumerInformation.setAlcoholPercentage(ALCOHOL_PERCENTAGE);
        consumerInformation.setNumberOfServings(0.25);
        product.setConsumerInformation(consumerInformation);
        product.setCustoms(CUSTOMS);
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
        product.setBarcodeIndicator(true);
        SIZE.setPrimarySizeDesc("primary");
        SIZE.setPrimarySizePosition(0);
        SIZE.setSecondarySizeDesc("secondary");
        SIZE.setSecondarySizePosition(1);
        product.setEcomExclusive(false);
        Season season = new Season("Spring", "2017");
        product.setSeason(season);
        final Product.ProductLife productLife = new Product.ProductLife();
        productLife.setTotalShelfLife("0");
        productLife.setPeriodIndicator(ProductEnums.PeriodIndicatorEnum.M);
        product.setProductLife(productLife);
        product.setSize(SIZE);
        product.setColourDesc("RED");
        product.setBaseTradeItemFormat(ProductEnums.BaseTradeItemFormat.EA);
        final List<Product.Pack> pack = new ArrayList<>();
        Product.Pack productPack = new Product.Pack();
        productPack.setPackID("000000000060084998DIS");
        pack.add(productPack);
        product.setPack(pack);

        final List<Version> versions = new ArrayList<>();
        Version version = new Version();
        version.setVersion(0);
        version.setDepth("Depth");
        version.setHeight("Height");
        version.setUnitsOfDimension("cm");
        version.setVolume("Volume");
        version.setUnitsOfVolume("ml");
        version.setGrossWeight("GrossWeight");
        version.setWidth("125.000");
        version.setUnitsOfWeight("GRM");
        Version.ComparativePricing comparativePricing = new Version.ComparativePricing();
        comparativePricing.setUnitsOfComparison("MMQ");
        comparativePricing.setValue(Double.valueOf(33));
        version.setComparativePricing(comparativePricing);

        List<String> shortCodes = asList("12345", "67890");
        List<String> ean8 = asList("12345678");
        List<String> ean13 = asList("0123456701234");
        List<String> upc = asList("01234567");
        List<String> upcA = asList("182289010021");


        Version.Barcodes barcode = new Version.Barcodes();
        barcode.setEan8(ean8);
        barcode.setUpc(upc);
        barcode.setEan13(ean13);
        barcode.setShortCode(shortCodes);
        barcode.setUpcA(upcA);

        version.setBarcodes(barcode);
        version.setDrainedWeight(33);
        version.setUnitNetWeight(55);

        versions.add(version);
        product.setVersion(versions);

        final List<Tax> taxes = new ArrayList<>();
        Tax tax = new Tax();

        tax.setCountry("GB");
        tax.setInputTaxIndicator("1");
        tax.setAgencyCode("code");

        final List<Tax.OutputTax> outputTaxList = new ArrayList<>();
        Tax.OutputTax outputTax = new Tax.OutputTax();
        outputTax.setOutputTaxType(1);
        outputTax.setClassification("A");
        outputTax.setCategory("ABCD");

        outputTaxList.add(outputTax);
        tax.setOutputTax(outputTaxList);


        final List<Tax.SplitTaxRate> splitTaxRateList = new ArrayList<>();
        Tax.SplitTaxRate splitTaxRate = new Tax.SplitTaxRate();
        splitTaxRate.setCategoryValue("ABCD");
        splitTaxRate.setClassificationValue("B");
        splitTaxRate.setPercentage(2.0);

        splitTaxRateList.add(splitTaxRate);
        tax.setSplitTaxRate(splitTaxRateList);

        taxes.add(tax);
        product.setTax(taxes);

        ProductProperties productProperties = new ProductProperties();
        productProperties.setBoxedHanging(ProductEnums.BoxedHanging.HANGING);
        productProperties.setCustomMade(false);
        productProperties.setSupplyChainType("F02");
        productProperties.setHazardousMaterialNumber("1263");
        productProperties.setHazardousMaterialDescription(ProductEnums.HazardousMaterialDescription.NAIL_POLISH_CLASS_3);
        product.setProperties(productProperties);

        final ProductGroups groups = new ProductGroups();
        groups.setOrder(ProductGroups.OrderType.DEPOSIT_PAID);
        groups.setHospOrderingGrpID("testId");
        product.setGroups(groups);
        final List<StrokeDescription> strokeDescriptions = new ArrayList<StrokeDescription>();
        StrokeDescription strokeDescription = new StrokeDescription();
        strokeDescription.setDescription("PANA PTX60 H/THEA");
        strokeDescription.setLanguage("EN");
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
        product.setSuspendedDate(SUSPENDED_DATE);
        final LegacySize legacySize = new LegacySize();
        legacySize.setPrimarySizeIndex(3);
        legacySize.setPrimarySizeRange("P2");
        legacySize.setSecondarySizeIndex(4);
        legacySize.setSecondarySizeRange("S2");
        product.setLegacySize(legacySize);
        final List<Colour> colourList = new ArrayList<>();
        Colour colour = new Colour();
        colour.setChart(ProductEnums.ColourChart.MANDS);
        colour.setCode("Y0");
        ColourDescription colourDescription = new ColourDescription();
        colourDescription.setDescription("BLACK");
        colourDescription.setLanguage("EN");
        List<ColourDescription> descriptionList = new ArrayList<>();
        descriptionList.add(colourDescription);
        colour.setDescriptions(descriptionList);
        colourList.add(colour);
        product.setColours(colourList);

        Supplier supplier = new Supplier();
        product.setSuppliers(Collections.singletonList(supplier));
        supplier.setSupplierID("M02391");
        Supplier.Factory factory = new Supplier.Factory();
        supplier.setFactories(Collections.singletonList(factory));
        factory.setFactoryID("1000009386");
        factory.setPrimaryFactory(false);
        Hierarchies hierarchies = new Hierarchies();
        hierarchies.setMerchandising("Womenswear");
        hierarchies.setProduct("G10-1000T");
        product.setHierarchies(hierarchies);
        product.setBoms(getBomList());
        product.setProductHierarchies(getDefaultProductHierarchies());

        return product;
    }

    private static List<BillOfMaterial> getBomList() {
        final BillOfMaterial billOfMaterial_1 = new BillOfMaterial();
        billOfMaterial_1.setBomProductId("000000000060120486");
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

    private static List<ProductHierarchy> getDefaultProductHierarchies() {

        final List<ProductHierarchy> productHierarchies = new ArrayList<>();

        ProductHierarchy productHierarchy8 = new ProductHierarchy();
        productHierarchy8.setNodeId("G8-T0441V");
        productHierarchy8.setNodeDescription("PANASONIC");
        productHierarchy8.setLevel("08");

        ProductHierarchy productHierarchy7 = new ProductHierarchy();
        productHierarchy7.setNodeId("G7-T0456");
        productHierarchy7.setNodeDescription("HOME THEATRE");
        productHierarchy7.setLevel("07");

        ProductHierarchy productHierarchy6 = new ProductHierarchy();
        productHierarchy6.setNodeId("G6-T048");
        productHierarchy6.setNodeDescription("HOME VIDEO");
        productHierarchy6.setLevel("06");

        ProductHierarchy productHierarchy5 = new ProductHierarchy();
        productHierarchy5.setNodeId("G5-T04");
        productHierarchy5.setNodeDescription("TECHNOLOGY");
        productHierarchy5.setLevel("05");

        ProductHierarchy productHierarchy4 = new ProductHierarchy();
        productHierarchy4.setNodeId("G4-30");
        productHierarchy4.setNodeDescription("Gifting");
        productHierarchy4.setLevel("04");

        ProductHierarchy productHierarchy3 = new ProductHierarchy();
        productHierarchy3.setNodeId("G3-05");
        productHierarchy3.setNodeDescription("HOME FURNISHINGS");
        productHierarchy3.setLevel("03");

        ProductHierarchy productHierarchy2 = new ProductHierarchy();
        productHierarchy2.setNodeId("G2-GM");
        productHierarchy2.setNodeDescription("GM1");
        productHierarchy2.setLevel("02");

        ProductHierarchy productHierarchy1 = new ProductHierarchy();
        productHierarchy1.setNodeId("MS");
        productHierarchy1.setNodeDescription("M&S Active Hierarchy");
        productHierarchy1.setLevel("01");

        productHierarchies.addAll(asList(productHierarchy8, productHierarchy7, productHierarchy6, productHierarchy5, productHierarchy4, productHierarchy3, productHierarchy2, productHierarchy1));

        return productHierarchies;
    }

    private static List<Tariffs> getTariffList() {
        final Tariffs tariffs = new Tariffs();
        final Tariff tariff = new Tariff();
        final List<Tariffs> tariffsList = new ArrayList<>();
        final List<Tariff> tariffList = new ArrayList<>();

        LocalDate startDate = LocalDate.of(2020, 9, 8);
        LocalDate endDate = LocalDate.of(2020, 9, 9);


        tariff.setStartDate(startDate);
        tariff.setEndDate(endDate);
        tariff.setTariffCode("TARIFF01");
        tariffList.add(tariff);

        tariffs.setCountryCode("GB");
        tariffs.setFunction("005");
        tariffs.setRecordTypeDescription(RECORD_TYPE_DESCRIPTION);
        tariffs.setTariff(tariffList);
        tariffsList.add(tariffs);
        return tariffsList;
    }

}
