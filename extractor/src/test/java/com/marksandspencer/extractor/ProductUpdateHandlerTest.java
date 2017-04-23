package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.Product;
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
import static org.mockito.Mockito.*;

/**
 * Created by c2072347 on 21/04/2017.
 */

public class ProductUpdateHandlerTest {

    private static final String UPDATE_EVENT_TYPE = "Product update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    @Test
    public void testHandlerIfProductIsUpdatedInDb() throws Exception{
        ProductRepository productRepository = mock(ProductRepository.class);
        EventHubService eventHubService = mock(EventHubService.class);
        ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        Product existingProduct = ProductFactory.getProduct_001();
        Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler ,"baseUrl" , "location-service.devk8s.mnsdigital.io");
        productUpdateHandler.processMessage(newProduct, existingProduct);

        verify(productRepository , times(1)).save(newProduct);


    }

    @Test
    public void testHandlerIfEventIsEmitted() throws Exception{
        ProductRepository productRepository = mock(ProductRepository.class);
        EventHubService eventHubService = mock(EventHubService.class);
        ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        Product existingProduct = ProductFactory.getProduct_001();
        Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler ,"baseUrl" , "location-service.devk8s.mnsdigital.io");
        productUpdateHandler.processMessage(newProduct, existingProduct);

        verify(eventHubService , times(1)).sendEvent(anyString());

    }

    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception{
        ProductRepository productRepository = mock(ProductRepository.class);
        EventHubService eventHubService = mock(EventHubService.class);
        ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        Product existingProduct = ProductFactory.getProduct_001();
        Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler ,"baseUrl" , "location-service.devk8s.mnsdigital.io");
        productUpdateHandler.processMessage(existingProduct, existingProduct);

        verify(eventHubService , never()).sendEvent(anyString());

    }

    @Test
    public void testHandlerIfEventHasMandatoryAttributesWhenTheProductIsChanged() throws Exception{
        ProductRepository productRepository = mock(ProductRepository.class);
        EventHubService eventHubService = mock(EventHubService.class);
        ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        Product existingProduct = ProductFactory.getProduct_001();
        Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler ,"baseUrl" , "location-service.devk8s.mnsdigital.io");
        ProductUpdateEvent event = productUpdateHandler.buildUpdateEvent(existingProduct, newProduct);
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
    public void testHandlerIfEventAttributesAreValidWhenTheProductIsChanged() throws Exception{
        ProductRepository productRepository = mock(ProductRepository.class);
        EventHubService eventHubService = mock(EventHubService.class);
        ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        Product existingProduct = ProductFactory.getProduct_001();
        Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler ,"baseUrl" , "location-service.devk8s.mnsdigital.io");
        ProductUpdateEvent event = productUpdateHandler.buildUpdateEvent(existingProduct, newProduct);

        assertEquals("Event Type should be "+UPDATE_EVENT_TYPE, UPDATE_EVENT_TYPE , event.getEventType());
        assertEquals("EventMessage is not valid"+UPDATE_EVENT_MESSAGE , UPDATE_EVENT_MESSAGE , event.getEventMetaData().getEventMessage());
        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);

    }

    @Test
    public void testHandlerIfEventMetaDataHasValidChangeAttributesWhenTheProductIsChanged() throws Exception{
        ProductRepository productRepository = mock(ProductRepository.class);
        EventHubService eventHubService = mock(EventHubService.class);
        ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductRepository(productRepository);

        Product existingProduct = ProductFactory.getProduct_001();
        Product newProduct = ProductFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler ,"baseUrl" , "location-service.devk8s.mnsdigital.io");
        ProductUpdateEvent event = productUpdateHandler.buildUpdateEvent(existingProduct, newProduct);

        assertTrue("Changed Attributes in eventmetadata should not be empty",event.getEventMetaData().getChangedAttributes().size() > 0);
        Map changedAttributes = event.getEventMetaData().getChangedAttributes();
        assertTrue(changedAttributes.containsKey("articleType") || changedAttributes.containsKey("description"));


    }

}
