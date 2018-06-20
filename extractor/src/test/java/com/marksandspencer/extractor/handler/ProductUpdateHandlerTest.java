package com.marksandspencer.extractor.handler;

import com.marksandspencer.common.service.ChangeTypeEnums;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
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

    private final ProductEventHandler productEventHandler = new ProductEventHandler();

    private final EventHubService eventHubService = mock(EventHubService.class);


    private final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();

    @Before
    public void before() {
        productUpdateHandler.setProductEventHandler(productEventHandler);
        productUpdateHandler.setProductRepository(productRepository);
        setField(productUpdateHandler, "sendEvents", true);
        productEventHandler.setEventHubService(eventHubService);
        setField(productEventHandler, "sendStatusChangeEvents", true);
        setField(productEventHandler, "sendAttributeChangeEvents", true);
        productUpdateHandler.setProductEventHandler(productEventHandler);

    }

    @Test
    public void testHandlerIfProductIsUpdatedInDbAndEventIsEmitted() throws Exception {
        setField(productEventHandler , BASE_URL , URL);
        productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);
        verify(eventHubService , times(2)).sendEvent(anyObject(), eq("ProductClothingAndHome"), eq(ChangeTypeEnums.UPDATE));
        verify(productRepository , times(1)).save(PRODUCT_UPDATED);
    }


    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception {
        setField(productEventHandler, BASE_URL, URL);
        productUpdateHandler.saveProduct(PRODUCT, PRODUCT);

        verify(eventHubService , never()).sendEvent(anyObject(), anyString(), anyObject());
        verify(productRepository , never()).save(PRODUCT_UPDATED);

    }

    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreInsertedInitially() throws Exception {
        setField(productEventHandler, BASE_URL, URL);
        productUpdateHandler.saveProduct(PRODUCT, null);

        verify(eventHubService , never()).sendEvent(anyObject(), anyString(), anyObject());
        verify(productRepository , times(1)).save(PRODUCT);
    }


}
