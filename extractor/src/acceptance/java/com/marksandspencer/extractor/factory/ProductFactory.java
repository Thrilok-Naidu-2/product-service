package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.utils.files.FileUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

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

    public  static Product getProduct_001() {
        final Product product = new Product();
        product.setProductId("000000021200085999");
        product.setParentProductId("000000000021200085");
        product.setProductType(ProductEnums.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        product.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Chocolate Cake");
        description.setTextDescType(ProductEnums.TextDescType.TILL);
        description.setTextLanguage("EN");
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        product.setStatus("Production");
        product.setOutletProduct("N");
        final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd");
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;
    }

    public static Product getProduct_001_Changed() {
        final Product product = new Product();
        product.setProductId("000000021200085999");
        product.setParentProductId("000000000021200085");
        product.setProductType(ProductEnums.ProductType.HARD_GOODS);
        product.setMerchandiseCat("A51020102");
        product.setProductCategory(ProductEnums.ProductCategory.VARIANT_ART);
        product.setAssortmentListType(ProductEnums.AssortmentListType.OUTLET);
        final List<Product.Description> productDescriptions = new ArrayList<>();
        final Product.Description description = new Product.Description();
        description.setTextDesc("Very Chocolatey Cake");
        productDescriptions.add(description);
        product.setProductDescriptions(productDescriptions);
        product.setStatus("Production");
        product.setOutletProduct("Y");
        final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd");
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;

    }

    public static List<Product> getProductsWithExpiredVersion0() {
        return getProductsWithVersionAs(ProductFactory::versionsWithExpiredVersion0);
    }

    public static List<Product> getProductsWithNoVersion0() {
        return getProductsWithVersionAs(ProductFactory::versionsWithNoVersion0);
    }

    public static List<Product> getProductsWithCorrectVersion0() {
        return getProductsWithVersionAs(ProductFactory::versionsWithCorrectVersion0);
    }

    public static List<Product> getProductsWithNoCurrentVersion() {
        return getProductsWithVersionAs(ProductFactory::versionsWithNoCurrentVersion);
    }

    public static List<Product> getProductsWithVersion0Removed() {
        return getProductsWithVersionAs(ProductFactory::versionsWithVersion0Removed);
    }

    public static List<Product> getProductsWithFutureVersionAndCorrectVersion0() {
        return getProductsWithVersionAs(ProductFactory::versionsWithFutureVersionAndCorrectVersion0);
    }

    public static List<Product> getProductsWithVersionAs(Supplier<List<Version>> versions) {
        Product productWithModifiedVersion = getProduct_001();
        productWithModifiedVersion.setAssortmentListType(ProductEnums.AssortmentListType.FOODS);
        productWithModifiedVersion.setVersion(versions.get());

        Product productWithDefaultVersion = getProduct_001();
        productWithDefaultVersion.setProductId("000000021200085998");

        return Arrays.asList(productWithModifiedVersion, productWithDefaultVersion);
    }

    public static List<Version> versionsWithExpiredVersion0() {
        List<Version> versions = getVersions();

        return versions;
    }

    public static List<Version> versionsWithNoVersion0() {
        List<Version> versions = getVersions();
        versions.remove(0);

        return versions;
    }

    public static List<Version> versionsWithCorrectVersion0() {
        List<Version> versions = getVersions();
        versions.set(0, versions.get(2));
        versions.get(0).setVersion(0);

        return versions;
    }

    public static List<Version> versionsWithNoCurrentVersion() {
        List<Version> versions = getVersions();
        versions.get(2).setRepStartDate(LocalDate.now().minus(10, ChronoUnit.DAYS));
        versions.get(2).setRepEndDate(LocalDate.now().minus(1, ChronoUnit.DAYS));

        return versions;
    }

    public static List<Version> versionsWithVersion0Removed() {
        List<Version> versions = getVersions();
        versions.remove(0);
        versions.get(1).setRepStartDate(LocalDate.now().minus(10, ChronoUnit.DAYS));
        versions.get(1).setRepEndDate(LocalDate.now().minus(1, ChronoUnit.DAYS));

        return versions;
    }

    public static List<Version> versionsWithFutureVersionAndCorrectVersion0() {
        List<Version> versions = getVersions();

        versions.get(0).setVersion(0);
        versions.get(0).setRepEndDate(LocalDate.now());
        versions.get(2).setRepEndDate(LocalDate.now());

        Version version3 = getVersion();
        version3.setVersion(20990929);
        version3.setUnitNetWeight(79);
        version3.setDrainedWeight(89);
        version3.setRepStartDate(LocalDate.now().plus(1, ChronoUnit.DAYS));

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
        version2.setVersion(20190929);
        version2.setUnitNetWeight(59);
        version2.setDrainedWeight(39);
        version2.setRepStartDate(LocalDate.now());

        return new ArrayList<>(Arrays.asList(version0, version1, version2));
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
        version.setUnitsOfVolume("MQ");
        Version.ComparativePricing comparativePricing = new Version.ComparativePricing();
        comparativePricing.setUnitsOfComparison("MMQ");
        comparativePricing.setValue(Double.valueOf(33));
        version.setComparativePricing(comparativePricing);
        return version;
    }

}