package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.event.ProductUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.handler.ProductEventHandler;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ProductEventHandlerTest {

    private static final String UPDATE_EVENT_TYPE = "Product update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "product-service.dev.platform.mnscorp.net";

    private static final Product PRODUCT = ProductFactory.getProduct_001();

    private static final Product PRODUCT_UPDATED = ProductFactory.getProduct_001_Changed();

    private final ProductEventHandler productEventHandler = new ProductEventHandler();

    @Test
    public void testHandlerIfEventHasMandatoryAttributesWhenTheProductIsChanged() throws Exception {
        ReflectionTestUtils.setField(productEventHandler, BASE_URL, URL);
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
        ReflectionTestUtils.setField(productEventHandler, BASE_URL, URL);
        final ProductUpdateEvent event = productEventHandler.buildUpdateEvent(PRODUCT_UPDATED, PRODUCT);

        assertEquals("Event Type should be "
                + UPDATE_EVENT_TYPE, UPDATE_EVENT_TYPE , event.getEventType());
        assertEquals("EventMessage is not valid"
                + UPDATE_EVENT_MESSAGE , UPDATE_EVENT_MESSAGE , event.getEventMetaData().getEventMessage());
        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);

    }

    @Test
    public void testHandlerIfEventMetaDataHasValidChangeAttributesWhenTheProductIsChanged() throws Exception {
        ReflectionTestUtils.setField(productEventHandler, BASE_URL, URL);
        final ProductUpdateEvent event = productEventHandler.buildUpdateEvent(PRODUCT_UPDATED, PRODUCT);

        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);
        final Map changedAttributes = event.getEventMetaData().getChangedAttributes();
        assertTrue(changedAttributes.containsKey("textDesc") || changedAttributes.containsKey("createdTimestamp"));


    }
}
