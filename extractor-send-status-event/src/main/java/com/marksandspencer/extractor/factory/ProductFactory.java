package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.Version;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;


@Component
public class ProductFactory {

    private static final String DEFAULT_PRODUCT_ID = "000000021200085999";

    public static Product getProduct_001() {
        final Product product = new Product();
        product.setProductId(DEFAULT_PRODUCT_ID);
        product.setStatus("04");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        List<Version> versions = new ArrayList<>(1);
        Version version = new Version();
        Version.Barcodes versionBarcodes = new Version.Barcodes();
        versionBarcodes.setUpc(asList("12345678"));
        version.setBarcodes(versionBarcodes);
        versions.add(version);
        product.setVersion(versions);

        final Instant instant = Instant.parse("2016-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;
    }

    public static Product getProduct_001_Changed() {
        final Product product = new Product();
        product.setProductId(DEFAULT_PRODUCT_ID);
        product.setStatus("05");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        List<Version> versions = new ArrayList<>(1);
        Version version = new Version();
        Version.Barcodes versionBarcodes = new Version.Barcodes();
        versionBarcodes.setUpc(asList("123"));
        version.setBarcodes(versionBarcodes);
        versions.add(version);
        product.setVersion(versions);

        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;
    }

    public static Product getProduct_001_UPC_Removed() {
        final Product product = new Product();
        product.setProductId(DEFAULT_PRODUCT_ID);
        product.setStatus("07");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;
    }

    public static Product getProduct_001_Deleted() {
        final Product product = new Product();
        product.setProductId(DEFAULT_PRODUCT_ID);
        product.setStatus("08");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        product.setLastUpdatedSource(instant);
        return product;
    }

    public static Product getDefaultProductOutDated() {
        final Product product = new Product();
        product.setProductId(DEFAULT_PRODUCT_ID);
        product.setStatus("04");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        product.setLastUpdatedSource(Instant.parse("2016-03-14T12:23:03Z"));
        return product;
    }


}
