package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.Version;
import com.marksandspencer.extractor.domain.event.ProductStatusEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static java.util.List.of;

public class ProductStatueEventFactory {

    public static final String PRODUCT_ID = "000000060139099002";

    public static final String PRODUCT_UPC = "20494650";

    public static final String ASSORTMENT_LIST_TYPE = "ClothingAndHome";

    public static final String STATUS_05 = "05";

    public static final String EVENT_NAME = "ProductStatus";

    public static final String EVENT_TYPE = "UPDATE";

    private static final String PATH_TO_RESOURCE = "product-service.dev.platform.mnscorp.net/api/products/v1/details/id/";

    private ProductStatueEventFactory() {

    }

    public static ProductStatusEvent buildProductStatusEvent() {

        final UUID eventId = UUID.randomUUID();

        final String eventUrl = PATH_TO_RESOURCE + PRODUCT_ID;

        final List<ProductStatusEvent.EventMessage> eventMessages = new ArrayList<>();

        ProductStatusEvent.EventMessage eventMessage = new ProductStatusEvent.EventMessage();
        eventMessage.setProductId(PRODUCT_ID);
        eventMessage.setAssortmentListType(ASSORTMENT_LIST_TYPE);
        eventMessage.setStatus(STATUS_05);
        eventMessage.setLastUpdatedSource(Instant.now());

        final List<ProductStatusEvent.Version> versions = new ArrayList<>();

        ProductStatusEvent.Version version = new ProductStatusEvent.Version();
        version.setVersion(1);

        Version.Barcodes barcodes = new Version.Barcodes();
        barcodes.setUpc(of(PRODUCT_UPC));
        version.setBarcodes(barcodes);

        versions.add(version);
        eventMessage.setVersion(versions);
        eventMessages.add(eventMessage);

        return new ProductStatusEvent(eventId.toString(), EVENT_NAME, EVENT_TYPE, eventUrl, Instant.now(), eventMessages);
    }
}
