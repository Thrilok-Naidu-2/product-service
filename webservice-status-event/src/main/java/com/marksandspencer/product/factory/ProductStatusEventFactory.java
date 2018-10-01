package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.domain.Version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class ProductStatusEventFactory {

	private static final String DEFAULT_PRODUCT_ID = "1234";

	private static final String DEFAULT_EVENT_ID = "5678";

	private static final String STATUS = "05";

	public static ProductStatusEvent getProductStatusEvent() {
		return getProductStatusEvent(DEFAULT_EVENT_ID, DEFAULT_PRODUCT_ID);
	}

	private static ProductStatusEvent getProductStatusEvent(final String eventId, final String productId) {
		final ProductStatusEvent product = new ProductStatusEvent();
		product.setEventId(eventId);
		product.setProductId(productId);
		product.setAssortmentListType("Outlet");
		product.setStatus(STATUS);
		product.setFirstStatusEvent(true);
		product.setVersion(getVersionList());
        product.setLastUpdatedSource(getFormattedTimestamp());
		product.setEventTime(getFormattedTimestamp());
		return product;
	}

	private static List<Version> getVersionList() {
		List<Version> versionList = new ArrayList<>();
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

}
