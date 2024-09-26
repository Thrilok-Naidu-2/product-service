package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.handler.event.ProductStatusEventHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ProductHandlerTest {

    private static final Product PRODUCT = ProductFactory.getProduct_001();

    private final ProductStatusEventHandler productStatusEventHandler = mock(ProductStatusEventHandler.class);

    private final ProductHandler productUpdateHandler = new ProductHandler();

    private static final String SEND_KAFKA_EVENTS_FLAG = "sendKafkaEvents";

    @BeforeEach
    public void before() {
        productUpdateHandler.setProductStatusEventHandler(productStatusEventHandler);
    }

    @Test
    public void testHandlerIfSendEventsFlagIsTrueAndProductStatusEventHandlerIsInvoked() throws Exception {
        setField(productUpdateHandler, SEND_KAFKA_EVENTS_FLAG, true);

        productUpdateHandler.processProduct(PRODUCT);

        verify(productStatusEventHandler, times(1)).process(any());
    }

}
