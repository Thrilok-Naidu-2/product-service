package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductLiveEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ProductLiveEventHandlerTest {

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);

    private final ProductLiveEventHandler productLiveEventHandler = new ProductLiveEventHandler(kafkaMessageSender);

    private String pathToProduct = "product-service.dev.platform.mnscorp.net/api/products/v1/details/id/";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "product-service.dev.platform.mnscorp.net";

    private static final String SEND_PRODUCT_LIVE_EVENTS_FLAG = "sendProductLiveEvent";

    private static final Product PRODUCT = ProductFactory.getProduct_001();

    private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

    @Test
    public void testHandlerIfProductIsMovedToStatus05AndEventIsEmitted() throws Exception {
        setField(productLiveEventHandler, SEND_PRODUCT_LIVE_EVENTS_FLAG, true);

        productLiveEventHandler.process(PRODUCT_UPDATED, PRODUCT);

        verify(kafkaMessageSender, times(1)).sendMessage(anyObject());
    }

    @Test
    public void testHandlerIfProductIsInStatus04AndEventIsNotEmitted() throws Exception {
        setField(productLiveEventHandler, SEND_PRODUCT_LIVE_EVENTS_FLAG, true);

        productLiveEventHandler.process(PRODUCT, null);

        verify(kafkaMessageSender, times(0)).sendMessage(anyObject());
    }

    @Test
    public void testHandlerIfProductInStatus05IsUpdatedAndEventIsNotEmitted() throws Exception {
        setField(productLiveEventHandler, SEND_PRODUCT_LIVE_EVENTS_FLAG, true);

        productLiveEventHandler.process(PRODUCT_UPDATED, PRODUCT_UPDATED);

        verify(kafkaMessageSender, times(0)).sendMessage(anyObject());
    }

    @Test
    public void testHandlerIfEventAttributesAreValidWhenTheProductIsMovedToStatus05() throws Exception {
        setField(productLiveEventHandler, BASE_URL, URL);

        final ProductLiveEvent ProductLiveEventData = productLiveEventHandler.buildEvent(PRODUCT_UPDATED);
        assertEquals(EventEnums.PRODUCT_LIVE_EVENT.value(), ProductLiveEventData.getEventName());
        assertEquals(ChangeTypeEnums.UPDATE.value(), ProductLiveEventData.getEventType());
        assertNotNull(ProductLiveEventData.getEventId());
        assertNotNull(ProductLiveEventData.getEventTime());
        assertEquals(pathToProduct + PRODUCT_UPDATED.getProductId(), ProductLiveEventData.getEventUrl());

        assertEquals(PRODUCT_UPDATED.getProductId(), ProductLiveEventData.getEventMessages().get(0).getProductId());
        assertEquals(PRODUCT_UPDATED.getAssortmentListType().value(), ProductLiveEventData.getEventMessages().get(0).getAssortmentListType());
        assertEquals(PRODUCT_UPDATED.getStatus(), ProductLiveEventData.getEventMessages().get(0).getStatus());
        assertEquals(PRODUCT_UPDATED.getVersion().get(0).getBarcodes().getUpc(), ProductLiveEventData.getEventMessages().get(0).getVersion().get(0).getBarcodes().getUpc());
        assertEquals(PRODUCT_UPDATED.getLastUpdatedSource(), ProductLiveEventData.getEventMessages().get(0).getLastUpdatedSource());
    }
}
