package com.marksandspencer.product.factory;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.domain.Version;

import java.time.Instant;
import java.util.Arrays;


public class ProductStatusEventFactory {

	private static final String DEFAULT_PRODUCT_ID = "1234";

	private static final String DEFAULT_EVENT_ID = "5678";

	public static ProductStatusEvent getProductStatusEvent() {
		return getProductStatusEvent(DEFAULT_EVENT_ID);
	}

	private static ProductStatusEvent getProductStatusEvent(final String eventId) {
		final ProductStatusEvent product = new ProductStatusEvent();
		product.setEventId(eventId);
		product.setProductId(DEFAULT_PRODUCT_ID);
		product.setAssortmentListType("Outlet");
		product.setStatus("05");
		product.setFirstStatusEvent(true);
		// product.getVersion().add(getVersion());
        product.setLastUpdatedSource(getFormattedTimestamp());
		product.setEventTime(getFormattedTimestamp());
		return product;
	}

	private static Version getVersion() {
		final Version.Barcodes barcodes = new Version.Barcodes();
		barcodes.setUpc(Arrays.asList("06478638"));
		barcodes.setEan13(Arrays.asList("4445615533451"));
		barcodes.setEan8(Arrays.asList("12345678"));
		barcodes.setShortCode(Arrays.asList("123"));
		Version version = new Version();
		version.setBarcodes(barcodes);
		version.setVersion(1);
		return version;
	}

	private static Instant getFormattedTimestamp() {
        return Instant.now();
    }

}
