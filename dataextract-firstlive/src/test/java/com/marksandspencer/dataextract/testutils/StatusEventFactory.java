package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.ProductStatusEvent;
import com.marksandspencer.dataextract.domain.Version;
import com.marksandspencer.dataextract.helper.Constant;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;


public class StatusEventFactory {

    private static final String DEFAULT_PRODUCT_ID = "1234";

    private static final String DEFAULT_EVENT_ID = "6899b2ec-c436-4ab7-98fe-b26781c67306";

    public static List<ProductStatusEvent> getProductsList() {
        final List<ProductStatusEvent> list = new ArrayList<>();
        list.add(StatusEventFactory.getProduct(DEFAULT_PRODUCT_ID, DEFAULT_EVENT_ID));
        list.add(StatusEventFactory.getProduct("5678", DEFAULT_EVENT_ID));
        return list;
    }

    public static ProductStatusEvent getDefaultProduct() {
        return StatusEventFactory.getProduct(DEFAULT_PRODUCT_ID, DEFAULT_EVENT_ID);
    }

    private static ProductStatusEvent getProduct(final String productId, final String eventId) {
        final ProductStatusEvent product = new ProductStatusEvent();
        product.setProductId(productId);
        product.setStatus(Constant.PRODUCT_LIVE_STATUS);
        product.setAssortmentListType("Outlet");
        product.setStatusActiveDate(Instant.now());
        product.setProductId(eventId);

        final List<Version> versions = new ArrayList<>();
        Version version = new Version();
        version.setVersion(0);

        List<String> shortCodes = asList("12345", "67890");
        List<String> ean8 = asList("12345678");
        List<String> ean13 = asList("0123456701234");
        List<String> upc = asList("01234567");

        Version.Barcodes barcode = new Version.Barcodes();
        barcode.setEan8(ean8);
        barcode.setUpc(upc);
        barcode.setEan13(ean13);
        barcode.setShortCode(shortCodes);

        version.setBarcodes(barcode);

        versions.add(version);
        product.setVersion(versions);

        return product;
    }
}
