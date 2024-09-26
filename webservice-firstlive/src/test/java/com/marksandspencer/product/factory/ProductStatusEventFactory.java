package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.domain.ProductStatusEventListing;
import com.marksandspencer.product.domain.Version;
import com.marksandspencer.product.helper.Constant;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class ProductStatusEventFactory {

    private static final String DEFAULT_PRODUCT_ID = "1234";

    private static final String DEFAULT_EVENT_ID = "5678";

    public static ProductStatusEvent getProductStatusEvent() {
        return getProductStatusEvent(DEFAULT_EVENT_ID, DEFAULT_PRODUCT_ID);
    }

    private static ProductStatusEvent getProductStatusEvent(final String eventId, final String productId) {
        final ProductStatusEvent product = new ProductStatusEvent();
        product.setEventId(eventId);
        product.setProductId(productId);
        product.setAssortmentListType("Outlet");
        product.setStatus(Constant.PRODUCT_LIVE_STATUS);
        product.setVersion(getVersionList());
        product.setStatusActiveDate(getFormattedTimestamp());
        return product;
    }

    private static ProductStatusEventListing getProductStatusEventList() {
        final ProductStatusEventListing productStatusEventListing = new ProductStatusEventListing();
        productStatusEventListing.setProductId("111111111100011111");
        productStatusEventListing.setStatus("05");
        productStatusEventListing.setAssortmentListType("Outlet");

        return productStatusEventListing;
    }

    private static List<Version> getVersionList() {
        final List<Version> versionList = new ArrayList<>();
        final Version.Barcodes barcodes = new Version.Barcodes();
        barcodes.setUpc(Arrays.asList("06478638"));
        barcodes.setEan13(Arrays.asList("4445615533451"));
        barcodes.setEan8(Arrays.asList("12345678"));
        barcodes.setShortCode(Arrays.asList("123"));
        Version version = new Version();
        version.setBarcodes(barcodes);
        version.setVersion(1);
        versionList.add(version);
        return versionList;
    }

    private static Instant getFormattedTimestamp() {
        return Instant.now();
    }

    public static List<ProductStatusEvent> getProductStatusEventsList() {
        final List<ProductStatusEvent> list = new ArrayList<>();
        list.add(getProductStatusEvent(DEFAULT_EVENT_ID, DEFAULT_PRODUCT_ID));
        list.add(getProductStatusEvent("7621", "5123"));
        return list;
    }

    public static PageImpl<ProductStatusEventListing> getProductStatusEventsListing() {
        final List<ProductStatusEventListing> list = new ArrayList<>();
        list.add(getProductStatusEventList());

        final PageImpl<ProductStatusEventListing> pageProductListings;
        pageProductListings = new PageImpl<>(list, PageRequest.of(0, 10), 1);
        return pageProductListings;
    }
}
