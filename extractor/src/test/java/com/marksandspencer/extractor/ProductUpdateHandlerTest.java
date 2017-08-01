package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.event.ProductUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.handler.ProductEventHandler;
import com.marksandspencer.extractor.handler.ProductUpdateHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyObject;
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

    private static final Product PRODUCT = ProductFactory.getProduct_001();

    private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

    private final ProductRepository productRepository = mock(ProductRepository.class);

    private final ProductEventHandler productEventHandler = mock(ProductEventHandler.class);

    private final ProductUpdateHandler productUpdateHandler = new ProductUpdateHandler();

    @Before
    public void before() {
        productUpdateHandler.setProductEventHandler(productEventHandler);
        productUpdateHandler.setProductRepository(productRepository);
    }

    @Test
    public void testHandlerIfProductIsUpdatedInDb() throws Exception {
        ReflectionTestUtils.setField(productUpdateHandler , BASE_URL , URL);
        productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

        verify(productRepository , times(1)).save(PRODUCT_UPDATED);


    }

    @Test
    public void testHandlerIfEventIsEmitted() throws Exception {
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

        //verify(eventHubService , times(1)).sendEvent(anyString());

    }

    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception {
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        productUpdateHandler.saveProduct(PRODUCT_UPDATED, PRODUCT);

        verify(productEventHandler , never()).sendEvent(anyObject(), anyObject());

    }

    @Test
    public void testHandlerIfEventHasMandatoryAttributesWhenTheProductIsChanged() throws Exception {
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        final ProductUpdateEvent event = productEventHandler.buildUpdateEvent(PRODUCT_UPDATED, PRODUCT);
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
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        final ProductUpdateEvent event = productEventHandler.buildUpdateEvent(PRODUCT_UPDATED, PRODUCT);

        assertEquals("Event Type should be "
                + UPDATE_EVENT_TYPE, UPDATE_EVENT_TYPE , event.getEventType());
        assertEquals("EventMessage is not valid"
                + UPDATE_EVENT_MESSAGE , UPDATE_EVENT_MESSAGE , event.getEventMetaData().getEventMessage());
        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);

    }

    @Test
    public void testHandlerIfEventMetaDataHasValidChangeAttributesWhenTheProductIsChanged() throws Exception {
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        final ProductUpdateEvent event = productEventHandler.buildUpdateEvent(PRODUCT_UPDATED, PRODUCT);

        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);
        final Map changedAttributes = event.getEventMetaData().getChangedAttributes();
        assertTrue(changedAttributes.containsKey("textDesc") || changedAttributes.containsKey("createdOn"));


    }

}
