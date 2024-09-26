package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.BillOfMaterial;
import com.marksandspencer.extractor.domain.persistence.Colour;
import com.marksandspencer.extractor.domain.persistence.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.Customs;
import com.marksandspencer.extractor.domain.persistence.LegacySize;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductGroups;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales;
import com.marksandspencer.extractor.domain.persistence.Supplier;
import com.marksandspencer.extractor.domain.persistence.Tax;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.enums.BomUnitQuantityEnum;
import com.marksandspencer.utils.files.FileUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Arrays.asList;

@Component
public class ProductFactory {

    private static final String productFileName = "sample-product.xml";

    private static final String productFileName_changed = "sample-product-updated.xml";

    public static String getI0016Message_SingleArticle_001() {
        return  FileUtils.readFile(productFileName);
    }

    public static String getI0016Message_SingleArticle_001_Changed() {
        return  FileUtils.readFile(productFileName_changed);
    }

    private static final String DEFAULT_PRODUCT_ID = "000000021200085999";

    private static final String LANGUAGE = "EN";

    private static final String RANGE_CODE = "rangeCode_1_1";

    public static Product getProduct_001() {
        final Product product = new Product();
        product.setProductId(DEFAULT_PRODUCT_ID);
        product.setParentProductId("000000000021200085");
        product.setLegacyProductId("06478636");
        product.setProductType(ProductEnums.ProductType.FASHION);
        product.setMerchandiseCat("A51020102");
        product.setHierarchyLevel8("F8-1123");
        product.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        product.setStatus("04");
        product.setColours(Arrays.asList(colour("BU", colourDescription("SILVER GREY", LANGUAGE))));
        product.setSize(size("", 1, "", 2));
        product.setLegacySize(legacySize(RANGE_CODE, 1, RANGE_CODE, 02));
        product.setOutletProduct("N");
        product.setOffset("50");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        Map<ProductEnums.BarcodeType, String> barcodes = new HashMap<ProductEnums.BarcodeType, String>();
        barcodes.put(ProductEnums.BarcodeType.UPC, "12345678");
        product.setBarcodes(barcodes);
        List<Version> versions = new ArrayList<>(1);
        Version version = new Version();
        Version.Barcodes versionBarcodes = new Version.Barcodes();
        versionBarcodes.setUpc(asList("12345678"));
        version.setBarcodes(versionBarcodes);
        versions.add(version);
        product.setVersion(versions);
        product.setTax(new ArrayList<Tax>());

        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Chocolate Cake");
        description.setTextLanguage(LANGUAGE);
        description.setTextDescType(ProductEnums.TextDescType.LONG);
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        final ProductGroups productGroups = new ProductGroups();
        productGroups.setOrder(ProductGroups.OrderType.NORMAL);
        productGroups.setHospOrderingGrpID("11223344");
        product.setGroups(productGroups);
        final StoreDisplaySales storeDisplaySales = new StoreDisplaySales();
        storeDisplaySales.setCouponAccepted(true);
        storeDisplaySales.setDisplayMethod(StoreDisplaySales.DisplayMethod.DISPLAY_PACK);
        storeDisplaySales.setServiceWarranty(false);
        storeDisplaySales.setHospStkMovementType(StoreDisplaySales.HospStkMoveType.AUTOMATIC);
        product.setStoreDisplaySales(storeDisplaySales);
        final Instant instant = Instant.parse("2016-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;
    }

    public static Product getProduct_002() {
        Product product = getProduct_001();
        product.setProductId("000000021200085988");
        product.setSize(size("", 1, "", 2));
        product.setLegacySize(legacySize(RANGE_CODE, 1, RANGE_CODE, 03));
        product.setColours(Arrays.asList(colour("BU", colourDescription("SILVER GREY", LANGUAGE))));
        return product;
    }

    public static Product getProduct_003() {
        Product product = getProduct_001();
        product.setProductId("000000021200085977");
        product.setColours(Arrays.asList(colour("ZU", colourDescription("SILVER BLUE", LANGUAGE))));
        product.setSize(size("", 1, "", 2));
        product.setLegacySize(legacySize("rangeCode_1_2", 1, RANGE_CODE, 02));
        return product;
    }

    public static Product getProduct_004() {
        Product product = getProduct_001();
        product.setProductId("000000021200085966");
        product.setColours(Arrays.asList(colour("KU", colourDescription("SILVER WHITE", LANGUAGE))));
        return product;
    }

    public static Product getProduct_005() {
        Product product = getProduct_001();
        product.setProductId("000000898");
        product.setStatus("05");
        return product;
    }

    public static List<Product> getProducts() {
        List<Product> productList = new ArrayList<>();
        productList.add(getProduct_001());
        productList.add(getProduct_002());
        return productList;
    }

    public static I0016Message getMessage() {
        return new I0016Message();
    }

    public static Product getProduct_001_Changed() {
        final Product product = new Product();
        product.setProductId(DEFAULT_PRODUCT_ID);
        product.setParentProductId("000000000021200085");
        product.setLegacyProductId("06478636");
        product.setProductType(ProductEnums.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        product.setStatus("05");
        product.setOutletProduct("Y");
        product.setOffset("51");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        Map<ProductEnums.BarcodeType, String> barcodes = new HashMap<ProductEnums.BarcodeType, String>();
        barcodes.put(ProductEnums.BarcodeType.UPC, "123");
        List<Version> versions = new ArrayList<>(1);
        Version version = new Version();
        Version.Barcodes versionBarcodes = new Version.Barcodes();
        versionBarcodes.setUpc(asList("123"));
        version.setBarcodes(versionBarcodes);
        versions.add(version);
        product.setVersion(versions);
        product.setBarcodes(barcodes);

        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Very Chocolatey Cake");
        description.setTextLanguage(LANGUAGE);
        description.setTextDescType(ProductEnums.TextDescType.LONG);
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;
    }

    public static Product getProduct_001_UPC_Removed() {
        final Product product = new Product();
        product.setProductId(DEFAULT_PRODUCT_ID);
        product.setParentProductId("000000000021200085");
        product.setProductType(ProductEnums.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        product.setStatus("07");
        product.setOutletProduct("Y");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        product.setOffset("51");
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Very Chocolatey Cake");
        description.setTextLanguage(LANGUAGE);
        description.setTextDescType(ProductEnums.TextDescType.LONG);
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;
    }

    public static Product getProduct_001_Deleted() {
        final Product product = new Product();
        product.setProductId(DEFAULT_PRODUCT_ID);
        product.setParentProductId("000000000021200085");
        product.setProductType(ProductEnums.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        product.setStatus("08");
        product.setOutletProduct("Y");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        product.setOffset("51");
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Very Chocolatey Cake");
        description.setTextLanguage(LANGUAGE);
        description.setTextDescType(ProductEnums.TextDescType.LONG);
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;
    }

    public static ProductDeleted getDefaultProductDeleted() {
        final ProductDeleted productDeleted = new ProductDeleted();
        productDeleted.setProductId(DEFAULT_PRODUCT_ID);
        productDeleted.setStatus("08");
        productDeleted.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        productDeleted.setLastUpdatedSource(Instant.parse("2018-03-14T13:23:03Z"));
        return productDeleted;
    }

    public static Product getDefaultProductOutDated() {
        final Product product = new Product();
        product.setProductId(DEFAULT_PRODUCT_ID);
        product.setStatus("04");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        product.setLastUpdatedSource(Instant.parse("2016-03-14T12:23:03Z"));
        return product;
    }

    public static Product getProductToDelete() {
        final Product productDeleted = new Product();
        productDeleted.setProductId(DEFAULT_PRODUCT_ID);
        productDeleted.setStatus("08");
        productDeleted.setOffset("49");
        productDeleted.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        productDeleted.setLastUpdatedSource(Instant.parse("2018-03-14T13:23:03Z"));
        return productDeleted;
    }

    public static Product getExistingProduct() {
        final Product product = getProduct_001();

        final List<BillOfMaterial> boms = new ArrayList<>();
        final BillOfMaterial bom1 = new BillOfMaterial();
        final BillOfMaterial bom2 = new BillOfMaterial();

        bom1.setBomProductId("00000000006000122");
        bom1.setUnitQuantity(BomUnitQuantityEnum.EA);
        bom1.setQuantity(2.00);
        boms.add(bom1);

        bom2.setBomProductId("00000000006000123");
        bom2.setUnitQuantity(BomUnitQuantityEnum.EA);
        bom2.setQuantity(2.00);
        boms.add(bom2);
        product.setBoms(boms);

        Customs customs = new Customs();
        customs.setCommodityCode("1905909010");
        product.setCustoms(customs);

        final List<Supplier> suppliers = new ArrayList<>();
        Supplier supplier1 = new Supplier();
        supplier1.setSupplierID("F07204");
        List<Supplier.Factory> factories = new ArrayList<>();
        Supplier.Factory factory = new Supplier.Factory();
        factory.setFactoryID("F07204");
        factory.setPrimaryFactory(false);
        factories.add(factory);
        supplier1.setFactories(factories);
        suppliers.add(supplier1);

        Supplier supplier2 = new Supplier();
        supplier2.setSupplierID("F07209");
        factory.setFactoryID("F07209");
        factory.setPrimaryFactory(false);
        factories.add(factory);
        supplier2.setFactories(factories);
        suppliers.add(supplier2);
        product.setSuppliers(suppliers);

        return product;
    }

    public static Product getNewProduct() {
        final Product product = getExistingProduct();

        product.getBoms().get(0).setUnitQuantity(BomUnitQuantityEnum.POR);
        product.getBoms().get(0).setQuantity(7.00);
        product.setStatus("06");
        product.getVersion().get(0).getBarcodes().getUpc().set(0, "456");
        product.getCustoms().setCommodityCode("1905909011");
        product.getSuppliers().get(0).setSupplierID("F07578");
        return product;
    }

    public static Product getProductWithDifferentOrder() {
        final Product product = getExistingProduct();

        List<BillOfMaterial> boms = new ArrayList<>();
        boms.add(product.getBoms().get(1));
        boms.add(product.getBoms().get(0));
        product.setBoms(boms);

        List<Supplier> suppliers = new ArrayList<>();
        suppliers.add(product.getSuppliers().get(1));
        suppliers.add(product.getSuppliers().get(0));
        product.setSuppliers(suppliers);

        return product;
    }

    public static List<Product> getProductsWithExpiredVersion0() {
        return getProductsWithVersionAs(versionsWithExpiredVersion0());
    }

    public static List<Product> getProductsWithNoVersion0Weights() {
        return getProductsWithVersionAs(versionsWithNoVersion0Weights());
    }

    public static List<Product> getProductsWithCorrectVersion0() {
        return getProductsWithVersionAs(versionsWithCorrectVersion0());
    }

    public static List<Product> getProductsWithNoCurrentVersion() {
        return getProductsWithVersionAs(versionsWithNoCurrentVersion());
    }

    public static List<Product> getProductsWithVersion0WeightsRemoved() {
        return getProductsWithVersionAs(versionsWithVersion0WeightsRemoved());
    }

    public static List<Product> getProductsWithFutureVersionAndVersion0HavingEndDateToday() {
        return getProductsWithVersionAs(versionsWithFutureVersionAndVersion0HavingEndDateToday());
    }

    public static List<Product> getProductsWithFutureVersionAndVersion0HavingStartDateToday() {
        return getProductsWithVersionAs(versionsWithFutureVersionAndVersion0HavingStartDateToday());
    }

    public static List<Product> getProductsWithVersionAs(List<Version> versions) {
        Product productWithModifiedVersion = getProduct_001();
        productWithModifiedVersion.setAssortmentListType(ProductEnums.AssortmentListType.FOODS);
        productWithModifiedVersion.setVersion(versions);

        Product productWithDefaultVersion = getProduct_001();
        productWithDefaultVersion.setProductId("000000021200085998");
        productWithDefaultVersion.setVersion(Arrays.asList(getVersion()));

        return Arrays.asList(productWithModifiedVersion, productWithDefaultVersion);
    }

    public static List<Version> versionsWithExpiredVersion0() {
        List<Version> versions = getVersions();

        return versions;
    }

    public static List<Version> versionsWithNoVersion0Weights() {
        List<Version> versions = getVersions();

        versions.get(0).setRepStartDate(null);
        versions.get(0).setRepEndDate(null);
        versions.get(0).setUnitNetWeight(null);
        versions.get(0).setDrainedWeight(null);

        return versions;
    }

    public static List<Version> versionsWithCorrectVersion0() {
        List<Version> versions = getVersions();
        versions.set(0, new Version(versions.get(2)));
        versions.get(0).setVersion(0);

        return versions;
    }

    public static List<Version> versionsWithNoCurrentVersion() {
        List<Version> versions = getVersions();
        //Set this for the future, we already have one expired
        versions.get(2).setRepStartDate(LocalDate.now().plus(1, ChronoUnit.DAYS));
        versions.get(2).setRepEndDate(LocalDate.now().plus(2, ChronoUnit.DAYS));

        return versions;
    }

    public static List<Version> versionsWithVersion0WeightsRemoved() {
        List<Version> versions = getVersions();

        versions.get(0).setRepStartDate(null);
        versions.get(0).setRepEndDate(null);
        versions.get(0).setUnitNetWeight(null);
        versions.get(0).setDrainedWeight(null);

        //Set this for the future, we already have one expired
        versions.get(2).setRepStartDate(LocalDate.now().plus(1, ChronoUnit.DAYS));
        versions.get(2).setRepEndDate(LocalDate.now().plus(2, ChronoUnit.DAYS));

        return versions;
    }

    public static List<Version> versionsWithFutureVersionAndVersion0HavingEndDateToday() {
        List<Version> versions = getVersions();

        versions.get(2).setRepStartDate(LocalDate.now().minus(10, ChronoUnit.DAYS));
        versions.get(2).setRepEndDate(LocalDate.now());

        versions.set(0, new Version(versions.get(2)));
        versions.get(0).setVersion(0);

        Version version3 = getVersion();
        version3.setVersion(20990929);
        version3.setUnitNetWeight(79);
        version3.setDrainedWeight(89);
        version3.setRepStartDate(LocalDate.now().plus(1, ChronoUnit.DAYS));

        versions.add(version3);

        return versions;
    }

    public static List<Version> versionsWithFutureVersionAndVersion0HavingStartDateToday() {
        List<Version> versions = getVersions();

        versions.get(2).setRepStartDate(LocalDate.now());
        versions.get(2).setRepEndDate(LocalDate.now().plus(9, ChronoUnit.DAYS));

        versions.set(0, new Version(versions.get(2)));
        versions.get(0).setVersion(0);

        Version version3 = getVersion();
        version3.setVersion(20990929);
        version3.setUnitNetWeight(79);
        version3.setDrainedWeight(89);
        version3.setRepStartDate(LocalDate.now().plus(10, ChronoUnit.DAYS));

        versions.add(version3);

        return versions;
    }

    public static List<Version> getVersions() {
        Version version0 = getVersion();
        version0.setRepEndDate(LocalDate.now().minus(1, ChronoUnit.DAYS));

        Version version1 = getVersion();
        version1.setVersion(20140927);
        version1.setUnitNetWeight(57);
        version1.setDrainedWeight(37);
        version1.setRepEndDate(LocalDate.now().minus(1, ChronoUnit.DAYS));

        Version version2 = getVersion();
        version2.setVersion(20190927);
        version2.setUnitNetWeight(59);
        version2.setDrainedWeight(39);
        version2.setRepStartDate(LocalDate.now());

        return new ArrayList<>(Arrays.asList(version0, version1, version2));
    }

    private static Version getVersion() {
        final Version.Barcodes barcodes = barcodes();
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
        version.setUnitsOfVolume("MQ");
        Version.ComparativePricing comparativePricing = new Version.ComparativePricing();
        comparativePricing.setUnitsOfComparison("MMQ");
        comparativePricing.setValue(Double.valueOf(33));
        version.setComparativePricing(comparativePricing);
        return version;
    }

    public static Version.Barcodes barcodes() {
        final Version.Barcodes barcodes = new Version.Barcodes();
        barcodes.setUpc(Arrays.asList("06478638"));
        barcodes.setEan13(Arrays.asList("4445615533451"));
        barcodes.setEan8(Arrays.asList("12345678"));
        barcodes.setShortCode(Arrays.asList("123"));

        return barcodes;
    }

    public static Colour colour(String code, ColourDescription... descriptions) {
        return new Colour(ProductEnums.ColourChart.MANDS, code, asList(descriptions));
    }

    public static ColourDescription colourDescription(String description, String language)  {
        return new ColourDescription(description, language);
    }

    public static Product.Size size(String primarySizeDesc, int primarySizePosition, String secondarySizeDesc, Integer secondarySizePosition) {
        return new Product.Size(primarySizeDesc, primarySizePosition, secondarySizeDesc, secondarySizePosition);
    }

    public static LegacySize legacySize(String primarySizeRange, int primarySizeIndex, String secondarySizeRange, Integer secondarySizeIndex) {
        return new LegacySize(primarySizeRange, primarySizeIndex, secondarySizeRange, secondarySizeIndex);
    }
}