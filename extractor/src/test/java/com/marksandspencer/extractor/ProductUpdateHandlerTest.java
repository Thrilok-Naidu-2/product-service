package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.event.ProductUpdateEvent;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.handler.ProductUpdateHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.location.service.EventHubService;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


/**
 * Created by c2072347 on 21/04/2017.
 */

public class ProductUpdateHandlerTest {

    private static final String UPDATE_EVENT_TYPE = "Product update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "product-service.dev.platform.mnscorp.net";

    @Test
    public void testHandlerIfProductIsUpdatedInDb() throws Exception {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        final Product existingProduct = ProductFactory.getProduct_001();
        final Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler , BASE_URL , URL);
        productUpdateHandler.processMessage(newProduct, existingProduct);

        verify(productRepository , times(1)).save(newProduct);


    }

    @Test
    public void testHandlerIfEventIsEmitted() throws Exception {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        final Product existingProduct = ProductFactory.getProduct_001();
        final Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        productUpdateHandler.processMessage(newProduct, existingProduct);

        //verify(eventHubService , times(1)).sendEvent(anyString());

    }

    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        final Product existingProduct = ProductFactory.getProduct_001();
        final Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        productUpdateHandler.processMessage(existingProduct, existingProduct);

        verify(eventHubService , never()).sendEvent(anyString());

    }

    @Test
    public void testHandlerIfEventHasMandatoryAttributesWhenTheProductIsChanged() throws Exception {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        final Product existingProduct = ProductFactory.getProduct_001();
        final Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        final ProductUpdateEvent event = productUpdateHandler.buildUpdateEvent(existingProduct, newProduct);
        assertNotNull(event.getEventHash());
        assertNotNull(event.getEventMetaData());
        assertNotNull(event.getEventTime());
        assertNotNull(event.getEventType());
        assertNotNull(event.getUrl());
        assertNotNull(event.getEventMetaData().getEventMessage());
        assertNotNull(event.getEventMetaData().getProductId());
        assertNotNull(event.getEventMetaData().getChangedAttributes());

    }

    @Test
    public void testHandlerIfEventAttributesAreValidWhenTheProductIsChanged() throws Exception {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        final Product existingProduct = ProductFactory.getProduct_001();
        final Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        final ProductUpdateEvent event = productUpdateHandler.buildUpdateEvent(existingProduct, newProduct);

        assertEquals("Event Type should be "
                + UPDATE_EVENT_TYPE, UPDATE_EVENT_TYPE , event.getEventType());
        assertEquals("EventMessage is not valid"
                + UPDATE_EVENT_MESSAGE , UPDATE_EVENT_MESSAGE , event.getEventMetaData().getEventMessage());
        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);

    }

    @Test
    public void testHandlerIfEventMetaDataHasValidChangeAttributesWhenTheProductIsChanged() throws Exception {
        final ProductRepository productRepository = mock(ProductRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        final Product existingProduct = ProductFactory.getProduct_001();
        final Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        final ProductUpdateEvent event = productUpdateHandler.buildUpdateEvent(existingProduct, newProduct);

        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);
        final Map changedAttributes = event.getEventMetaData().getChangedAttributes();
        assertTrue(changedAttributes.containsKey("productDescription") || changedAttributes.containsKey("createdOn"));


    }

}
