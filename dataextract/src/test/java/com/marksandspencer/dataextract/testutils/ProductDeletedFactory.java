package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.ProductEnums;
import com.marksandspencer.dataextract.domain.deletedupc.ProductDeleted;
import com.marksandspencer.dataextract.domain.deletedupc.ProductDeletedVersion;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;


public class ProductDeletedFactory {


    private static final String aValidProductId = "111111111100011113";

    private static final String anotherValidProductId = "000000022498216004";

    private static final String anInValidProductId = "000000022498216005";

    /** This list of deleted products contains valid (lastUpdatedSource < daysToMinus days) and not valid (lastUpdatedSource > daysToMinus days) products. */
    public static List<ProductDeleted> getProductsList(final int daysToMinus) {
        final List<ProductDeleted> list = new ArrayList<>();

        List<ProductDeleted> expectedProductList = getExpectedProductsList(daysToMinus);
        list.addAll(expectedProductList);

        Instant fourteenDaysBack = ZonedDateTime.now(ZoneOffset.UTC).minusDays(daysToMinus).toInstant();
        list.add(ProductDeletedFactory.getDeletedProduct(anInValidProductId, fourteenDaysBack));

        return list;
    }

    /** This list of product contains valid (lastUpdatedSource < daysToMinus days) products only. */

    public static List<ProductDeleted> getExpectedProductsList(final int daysToMinus) {
        final List<ProductDeleted> list = new ArrayList<>();
        list.add(ProductDeletedFactory.getDeletedProduct(aValidProductId, Instant.now()));

        Instant thirteenDaysBack = ZonedDateTime.now(ZoneOffset.UTC).minusDays(daysToMinus - 1).toInstant();
        list.add(ProductDeletedFactory.getDeletedProduct(anotherValidProductId, thirteenDaysBack));

        return list;
    }

    private static ProductDeleted getDeletedProduct(final String productId, Instant lastUpdatedSource) {
        final ProductDeleted product = new ProductDeleted();
        product.setProductId(productId);
        product.setStatus("05");
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        product.setLastUpdatedSource(lastUpdatedSource);
        List<ProductDeletedVersion> versions = new ArrayList<>();
        ProductDeletedVersion version = getVersion();
        ProductDeletedVersion.Barcodes barCode = getStaticBarCode();
        version.setBarcodes(barCode);
        versions.add(version);
        product.setVersion(versions);
        return product;
    }

    private static ProductDeletedVersion.Barcodes getStaticBarCode() {
        List<String> shortCodes = asList("12345", "67890");
        List<String> ean8 = asList("12345678");
        List<String> ean13 = asList("0123456701234");
        List<String> upc = asList("01234567");
        List<String> upcA = asList("182289010021");
        ProductDeletedVersion.Barcodes barcode = new ProductDeletedVersion.Barcodes();
        barcode.setEan8(ean8);
        barcode.setUpc(upc);
        barcode.setEan13(ean13);
        barcode.setShortCode(shortCodes);
        barcode.setUpcA(upcA);
        return barcode;
    }

    private static ProductDeletedVersion getVersion() {
        ProductDeletedVersion version = new ProductDeletedVersion();
        version.setVersion(0);
        return version;
    }
}
