package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.location.service.EventHubService;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


/**
 * Created by c2072347 on 21/04/2017.
 */

public class ProductUpdateHandlerTest {

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "product-service.dev.platform.mnscorp.net";

    private static final Product PRODUCT = ProductFactory.getProduct_001();

    private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

    private final ProductRepository productRepository = mock(ProductRepository.class);

    //private final ProductEventHandler productEventHandler = mock(ProductEventHandler.class);

    private final ProductEventHandler productEventHandler = new ProductEventHandler();

    private final EventHubService eventHubService = mock(EventHubService.class);

    private final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();

    @Before
    public void before() {
        productUpdateHandler.setProductEventHandler(productEventHandler);
        productUpdateHandler.setProductRepository(productRepository);
        productEventHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductEventHandler(productEventHandler);
    }

    @Test
    public void testHandlerIfProductIsUpdatedInDb() throws Exception {
        ReflectionTestUtils.setField(productEventHandler , BASE_URL , URL);
        productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

        verify(productRepository , times(1)).save(PRODUCT_UPDATED);
    }

    @Test
    public void testHandlerIfEventIsEmitted() throws Exception {
        ReflectionTestUtils.setField(productEventHandler, BASE_URL, URL);
        productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

        verify(eventHubService , times(1)).sendEventAsync(anyString());
        verify(productRepository , times(1)).save(PRODUCT_UPDATED);

    }

    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception {
        ReflectionTestUtils.setField(productEventHandler, BASE_URL, URL);
        productUpdateHandler.saveProduct(PRODUCT, PRODUCT);

        verify(eventHubService , never()).sendEventAsync(anyString());
        verify(productRepository , never()).save(PRODUCT_UPDATED);

    }

}
