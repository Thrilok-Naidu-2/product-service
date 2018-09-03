package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Colour;
import com.marksandspencer.extractor.domain.persistence.ColourDescription;
import com.marksandspencer.extractor.domain.persistence.LegacySize;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.ProductGroups;
import com.marksandspencer.extractor.domain.persistence.StoreDisplaySales;
import com.marksandspencer.extractor.domain.persistence.Tax;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Arrays.asList;


@Component
public class ProductFactory {

    private static final String DEFAULT_PRODUCT_ID = "000000021200085999";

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
        description.setTextLanguage("EN");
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
        description.setTextLanguage("EN");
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
        description.setTextLanguage("EN");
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
        description.setTextLanguage("EN");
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
