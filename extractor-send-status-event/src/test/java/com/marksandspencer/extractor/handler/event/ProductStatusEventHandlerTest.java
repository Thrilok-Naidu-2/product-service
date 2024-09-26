package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.extractor.domain.enums.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.FailedProductStatusEventRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ProductStatusEventHandlerTest {

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);

    private final FailedProductStatusEventRepository failedProductStatusEventRepository = mock(FailedProductStatusEventRepository.class);

    private final ProductStatusEventHandler productStatusEventHandler = new ProductStatusEventHandler(kafkaMessageSender, failedProductStatusEventRepository);

    private String pathToProduct = "product-service.dev.platform.mnscorp.net/api/products/v1/details/id/";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "product-service.dev.platform.mnscorp.net";

    private static final String SEND_PRODUCT_STATUS_EVENT_FLAG = "sendStatusEvent";

    private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

    @Test
    public void testHandlerIfProductStatusEventIsEmitted() throws Exception {
        setField(productStatusEventHandler, SEND_PRODUCT_STATUS_EVENT_FLAG, true);

        productStatusEventHandler.process(PRODUCT_UPDATED);

        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    @Test
    public void testHandlerIfEventAttributesAreValid() throws Exception {
        setField(productStatusEventHandler, BASE_URL, URL);

        final ProductStatusEvent productStatusEventData = productStatusEventHandler.buildEvent(PRODUCT_UPDATED);
        assertEquals(EventEnums.PRODUCT_STATUS_EVENT.value(), productStatusEventData.getEventName());
        assertEquals(ChangeTypeEnums.UPDATE.value(), productStatusEventData.getEventType());
        assertNotNull(productStatusEventData.getEventId());
        assertNotNull(productStatusEventData.getEventTime());
        assertEquals(pathToProduct + PRODUCT_UPDATED.getProductId(), productStatusEventData.getEventUrl());

        assertEquals(PRODUCT_UPDATED.getProductId(), productStatusEventData.getEventMessages().get(0).getProductId());
        assertEquals(PRODUCT_UPDATED.getAssortmentListType().value(), productStatusEventData.getEventMessages().get(0).getAssortmentListType());
        assertEquals(PRODUCT_UPDATED.getStatus(), productStatusEventData.getEventMessages().get(0).getStatus());
        assertEquals(PRODUCT_UPDATED.getVersion().get(0).getBarcodes().getUpc(), productStatusEventData.getEventMessages().get(0).getVersion().get(0).getBarcodes().getUpc());
        assertEquals(PRODUCT_UPDATED.getLastUpdatedSource(), productStatusEventData.getEventMessages().get(0).getLastUpdatedSource());
    }
}
