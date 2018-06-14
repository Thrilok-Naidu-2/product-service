package com.marksandspencer.extractor.handler;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.handler.event.ProductUpcDeleteEventHandler;
import com.marksandspencer.extractor.handler.event.ProductUpdateEventHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.common.service.EventHubService;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;


public class ProductUpdateHandlerTest {

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "product-service.dev.platform.mnscorp.net";

    private static final Product PRODUCT = ProductFactory.getProduct_001();

    private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

    private final ProductRepository productRepository = mock(ProductRepository.class);

    private final ProductUpdateEventHandler productUpdateEventHandler = new ProductUpdateEventHandler();

    private final EventHubService eventHubService = mock(EventHubService.class);


    private final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();

    private final ProductUpcDeleteEventHandler productUpcDeleteEventHandler = new ProductUpcDeleteEventHandler();

    @Before
    public void before() {
        productUpdateHandler.setProductUpdateEventHandler(productUpdateEventHandler);
        productUpdateHandler.setProductRepository(productRepository);
        setField(productUpdateHandler, "sendEvents", true);
        productUpdateEventHandler.setEventHubService(eventHubService);
        setField(productUpdateEventHandler, "sendStatusChangeEvents", true);
        setField(productUpdateEventHandler, "sendAttributeChangeEvents", true);
        productUpdateHandler.setProductUpcDeleteEventHandler(productUpcDeleteEventHandler);

    }

    @Test
    public void testHandlerIfProductIsUpdatedInDbAndEventIsEmitted() throws Exception {
        setField(productUpdateEventHandler, BASE_URL , URL);
        productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);
        verify(eventHubService , times(2)).sendEvent(anyObject(), eq("ProductClothingAndHome"), eq(ChangeTypeEnums.UPDATE));
        verify(productRepository , times(1)).save(PRODUCT_UPDATED);
    }


    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception {
        setField(productUpdateEventHandler, BASE_URL, URL);
        productUpdateHandler.saveProduct(PRODUCT, PRODUCT);

        verify(eventHubService , never()).sendEvent(anyObject(), anyString(), anyObject());
        verify(productRepository , never()).save(PRODUCT_UPDATED);

    }


}
