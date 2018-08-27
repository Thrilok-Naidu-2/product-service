package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductLiveEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductEnums;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

public class ProductLiveEventHandlerTest {

    private static final String STATUS_05 = "05";

    private static final String DUMMY_PRODUCT_ID = "1234567";

    private static final String DUMMY_MESSAGE_ID = "afc74b2342d911e8a3cb00001a760314";

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);

    private final ProductLiveEventHandler productLiveEventHandler = new ProductLiveEventHandler(kafkaMessageSender);

    private String pathToProduct = "product-service.dev.platform.mnscorp.net/api/products/v1/details/id/";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "product-service.dev.platform.mnscorp.net";

    @Test
    public void testHandlerIfEventAttributesAreValidWhenTheProductIsMovedToStatus05() throws Exception {
        Product product = buildProduct();

        ReflectionTestUtils.setField(productLiveEventHandler, BASE_URL, URL);

        final ProductLiveEvent ProductLiveEventData = productLiveEventHandler.buildEvent(product);
        assertEquals(EventEnums.PRODUCT_LIVE_EVENT.value(), ProductLiveEventData.getEventName());
        assertEquals(ChangeTypeEnums.UPDATE.value(), ProductLiveEventData.getEventType());
        assertNotNull(ProductLiveEventData.getEventId());
        assertNotNull(ProductLiveEventData.getEventTime());
        assertEquals(pathToProduct + product.getProductId(), ProductLiveEventData.getEventUrl());

        assertEquals(product.getProductId(), ProductLiveEventData.getEventMessages().get(0).getProductId());
        assertEquals(product.getAssortmentListType().value(), ProductLiveEventData.getEventMessages().get(0).getAssortmentListType());
        assertEquals(product.getStatus(), ProductLiveEventData.getEventMessages().get(0).getStatus());
        assertEquals(product.getVersion().get(0).getBarcodes().getUpc(), ProductLiveEventData.getEventMessages().get(0).getVersion().get(0).getBarcodes().getUpc());
        assertEquals(product.getLastUpdatedSource(), ProductLiveEventData.getEventMessages().get(0).getLastUpdatedSource());
    }

    Product buildProduct() {
        Product product = new Product();
        product.setProductId(DUMMY_PRODUCT_ID);
        product.setStatus(STATUS_05);
        product.setAssortmentListType(ProductEnums.AssortmentListType.C_AND_H);
        List<Version> versions = new ArrayList<>();
        Version version = new Version();
        version.setVersion(1);
        Version.Barcodes barcodes = new Version.Barcodes();
        barcodes.setUpc(Arrays.asList("11111"));
        version.setBarcodes(barcodes);
        versions.add(version);
        product.setVersion(versions);
        product.setLastUpdatedSource(Instant.now());
        product.setMessageId(DUMMY_MESSAGE_ID);
        return product;
    }
}
