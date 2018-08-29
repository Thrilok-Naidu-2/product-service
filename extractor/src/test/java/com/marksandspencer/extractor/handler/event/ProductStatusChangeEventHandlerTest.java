package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductStatusChangeEvent;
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

public class ProductStatusChangeEventHandlerTest {

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);

    private final ProductStatusChangeEventHandler productStatusChangeEventHandler = new ProductStatusChangeEventHandler(kafkaMessageSender);

    private String pathToProduct = "product-service.dev.platform.mnscorp.net/api/products/v1/details/id/";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "product-service.dev.platform.mnscorp.net";

    private static final String SEND_PRODUCT_STATUS_CHANGE_EVENT_FLAG = "sendStatusChangeEvent";

    private static final Product PRODUCT = ProductFactory.getProduct_001();

    private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

    @Test
    public void testHandlerIfProductIsMovedToStatus05AndEventIsEmitted() throws Exception {
        setField(productStatusChangeEventHandler, SEND_PRODUCT_STATUS_CHANGE_EVENT_FLAG, true);

        productStatusChangeEventHandler.process(PRODUCT_UPDATED, PRODUCT);

        verify(kafkaMessageSender, times(1)).sendMessage(anyObject());
    }

    @Test
    public void testHandlerIfProductInStatus05IsUpdatedAndEventIsNotEmitted() throws Exception {
        setField(productStatusChangeEventHandler, SEND_PRODUCT_STATUS_CHANGE_EVENT_FLAG, true);

        productStatusChangeEventHandler.process(PRODUCT_UPDATED, PRODUCT_UPDATED);

        verify(kafkaMessageSender, times(0)).sendMessage(anyObject());
    }

    @Test
    public void testHandlerIfEventAttributesAreValid() throws Exception {
        setField(productStatusChangeEventHandler, BASE_URL, URL);

        final ProductStatusChangeEvent productStatusChangeEventData = productStatusChangeEventHandler.buildEvent(PRODUCT_UPDATED);
        assertEquals(EventEnums.PRODUCT_STATUS_CHANGE_EVENT.value(), productStatusChangeEventData.getEventName());
        assertEquals(ChangeTypeEnums.UPDATE.value(), productStatusChangeEventData.getEventType());
        assertNotNull(productStatusChangeEventData.getEventId());
        assertNotNull(productStatusChangeEventData.getEventTime());
        assertEquals(pathToProduct + PRODUCT_UPDATED.getProductId(), productStatusChangeEventData.getEventUrl());

        assertEquals(PRODUCT_UPDATED.getProductId(), productStatusChangeEventData.getEventMessages().get(0).getProductId());
        assertEquals(PRODUCT_UPDATED.getAssortmentListType().value(), productStatusChangeEventData.getEventMessages().get(0).getAssortmentListType());
        assertEquals(PRODUCT_UPDATED.getStatus(), productStatusChangeEventData.getEventMessages().get(0).getStatus());
        assertEquals(PRODUCT_UPDATED.getVersion().get(0).getBarcodes().getUpc(), productStatusChangeEventData.getEventMessages().get(0).getVersion().get(0).getBarcodes().getUpc());
        assertEquals(PRODUCT_UPDATED.getLastUpdatedSource(), productStatusChangeEventData.getEventMessages().get(0).getLastUpdatedSource());
    }
}
