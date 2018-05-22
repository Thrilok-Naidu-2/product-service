package com.marksandspencer.extractor.handler;

import com.marksandspencer.common.service.EventMetaData;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.factory.ProductFactory;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.HashMap;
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
        Map<String, String> changedAttributes = new HashMap();
        changedAttributes.put("status", "05");
        ReflectionTestUtils.setField(productEventHandler, BASE_URL, URL);
        final EventMetaData eventMetaData = productEventHandler.buildUpdateEvent(buildProduct(), changedAttributes);
        assertNotNull(eventMetaData.getId());
        assertNotNull(eventMetaData.getChangedAttributes());
        assertNotNull(eventMetaData.getUrl());
        assertNotNull(eventMetaData.getEventTrigger());

    }

    @Test
    public void testHandlerIfEventAttributesAreValidWhenTheProductIsChanged() throws Exception {
        Map<String, String> changedAttributes = new HashMap();
        changedAttributes.put("status", "05");
        ReflectionTestUtils.setField(productEventHandler, BASE_URL, URL);
        final EventMetaData eventMetaData = productEventHandler.buildUpdateEvent(PRODUCT_UPDATED, changedAttributes);

        assertTrue("Changed Attributes map should have one entry", eventMetaData.getChangedAttributes().size() == 1);
        assertTrue("EventTrigger should be SAP", eventMetaData.getChangedAttributes().get("status").equals("05"));
        assertEquals(eventMetaData.getEventTrigger().getSourceTriggerID(), PRODUCT_UPDATED.getMessageId());
        assertEquals(eventMetaData.getEventTrigger().getTriggerTimestamp().toString(), PRODUCT_UPDATED.getLastUpdatedSource().toString());
    }

    Product buildProduct() {
        Product product = new Product();
        product.setProductId("1234567");
        product.setStatus("05");
        product.setLastUpdatedSource(Instant.now());
        product.setMessageId("afc74b2342d911e8a3cb00001a760314");
        return product;

    }
}
